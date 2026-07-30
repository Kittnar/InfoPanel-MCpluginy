package cz.kittnar.gadgets.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import cz.kittnar.gadgets.GadgetManager;
import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.model.GadgetDefinition;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lehké vestavěné REST API (JDK {@link HttpServer}, žádný externí web framework
 * - viz komentář v build.gradle.kts proč). Slouží k budoucímu propojení s
 * webovým obchodem/panelem (odemykání gadgetů po nákupu, zobrazení katalogu...).
 *
 * <p>Autentizace: hlavička {@code X-API-Key} musí odpovídat {@code config.yml: api.api-key}
 * (nebo env proměnné {@code KITTNAR_API_KEY}, pokud je nastavená - ta má přednost).
 */
public final class ApiServer {

    private static final Pattern PLAYER_GADGETS = Pattern.compile("^/api/players/([^/]+)/gadgets$");
    private static final Pattern GADGET_ACTION = Pattern.compile("^/api/players/([^/]+)/gadgets/([^/]+)/(unlock|equip)$");

    private final KittnarGadgetsPlugin plugin;
    private final GadgetManager manager;
    private final ObjectMapper mapper = new ObjectMapper();
    private HttpServer server;

    public ApiServer(KittnarGadgetsPlugin plugin, GadgetManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    public void start() throws IOException {
        int port = plugin.getConfig().getInt("api.port", 8090);
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", this::handle);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        plugin.getLogger().info("Kittnar REST API naslouchá na portu " + port + ".");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            if (!isAuthorized(exchange)) {
                respond(exchange, 401, Map.of("error", "Neplatný nebo chybějící X-API-Key."));
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("GET".equals(method) && "/api/gadgets".equals(path)) {
                handleCatalog(exchange);
                return;
            }

            Matcher playerGadgets = PLAYER_GADGETS.matcher(path);
            if ("GET".equals(method) && playerGadgets.matches()) {
                handlePlayerGadgets(exchange, playerGadgets.group(1));
                return;
            }

            Matcher action = GADGET_ACTION.matcher(path);
            if ("POST".equals(method) && action.matches()) {
                handleGadgetAction(exchange, action.group(1), action.group(2), action.group(3));
                return;
            }

            respond(exchange, 404, Map.of("error", "Neznámý endpoint."));
        } catch (Exception e) {
            plugin.getLogger().warning("Chyba při obsluze API požadavku: " + e.getMessage());
            respond(exchange, 500, Map.of("error", "Interní chyba serveru."));
        }
    }

    private void handleCatalog(HttpExchange exchange) throws IOException {
        List<GadgetDefinition> catalog = manager.registry().allDefinitions();
        respond(exchange, 200, catalog);
    }

    private void handlePlayerGadgets(HttpExchange exchange, String rawUuid) throws IOException {
        UUID uuid;
        try {
            uuid = UUID.fromString(rawUuid);
        } catch (IllegalArgumentException e) {
            respond(exchange, 400, Map.of("error", "Neplatné UUID."));
            return;
        }
        respond(exchange, 200, Map.of(
                "owned", manager.owned(uuid),
                "equipped", manager.equipped(uuid).orElse(null)
        ));
    }

    private void handleGadgetAction(HttpExchange exchange, String rawUuid, String gadgetId, String action) throws IOException {
        UUID uuid;
        try {
            uuid = UUID.fromString(rawUuid);
        } catch (IllegalArgumentException e) {
            respond(exchange, 400, Map.of("error", "Neplatné UUID."));
            return;
        }
        if (manager.registry().find(gadgetId).isEmpty()) {
            respond(exchange, 404, Map.of("error", "Neexistující gadget."));
            return;
        }

        boolean ok = switch (action) {
            case "unlock" -> manager.unlock(uuid, gadgetId);
            case "equip" -> manager.repository().owns(uuid, gadgetId)
                    && setEquippedByApi(uuid, gadgetId);
            default -> false;
        };

        respond(exchange, ok ? 200 : 409, Map.of("success", ok));
    }

    private boolean setEquippedByApi(UUID uuid, String gadgetId) {
        manager.repository().setEquippedGadget(uuid, gadgetId);
        return true;
    }

    private boolean isAuthorized(HttpExchange exchange) {
        String expected = System.getenv("KITTNAR_API_KEY");
        if (expected == null || expected.isBlank()) {
            expected = plugin.getConfig().getString("api.api-key", "change-this-api-key");
        }
        List<String> provided = exchange.getRequestHeaders().get("X-API-Key");
        return provided != null && !provided.isEmpty() && expected.equals(provided.get(0));
    }

    private void respond(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] json = mapper.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, json.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(json);
        }
    }
}
