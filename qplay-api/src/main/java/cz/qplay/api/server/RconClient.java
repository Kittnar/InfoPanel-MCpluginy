package cz.qplay.api.server;

import org.springframework.stereotype.Component;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Klient pro Source RCON protokol (Minecraft/Paper server ho používá beze
 * změny). Formát paketu je little-endian: int32 délka (počítá se od
 * requestId dál, tedy nezahrnuje samo sebe), int32 requestId, int32 typ,
 * payload, a dva nulové byty na konci.
 * <p>
 * Spojení je záměrně krátkodobé - na každý příkaz i ping se otevře nový
 * socket, přihlásí se a zase zavře. Žádné poolování ani udržování spojení
 * mezi requesty, RCON příkazy z panelu nejsou natolik časté, aby to vadilo.
 */
@Component
public class RconClient {

    private static final int TYPE_EXEC_COMMAND = 2;
    private static final int TYPE_AUTH = 3;

    private static final int CONNECT_TIMEOUT_MS = 2000;
    private static final int READ_TIMEOUT_MS = 3000;

    private final AtomicInteger requestIdSeq = new AtomicInteger(1);

    /**
     * Přihlásí se na daný RCON server, pošle jeden příkaz a vrátí text
     * odpovědi. Minecraft/Paper RCON odpovědi se ve velké většině případů
     * vejdou do jednoho paketu (SERVERDATA_RESPONSE_VALUE), takže se čte
     * jen ten jeden paket.
     */
    public String sendCommand(String host, int port, String password, String command) {
        try (Socket socket = openSocket(host, port)) {
            login(socket, password);
            RconPacket response = sendPacket(socket, TYPE_EXEC_COMMAND, command);
            return response.payload();
        } catch (IOException e) {
            throw new RconException("Nepodařilo se odeslat RCON příkaz: " + e.getMessage(), e);
        }
    }

    /** Zkusí se připojit a přihlásit - použití pro rychlou kontrolu dostupnosti serveru. */
    public boolean ping(String host, int port, String password) {
        try (Socket socket = openSocket(host, port)) {
            login(socket, password);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Socket openSocket(String host, int port) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        socket.setSoTimeout(READ_TIMEOUT_MS);
        return socket;
    }

    private void login(Socket socket, String password) throws IOException {
        RconPacket response = sendPacket(socket, TYPE_AUTH, password);
        if (response.requestId() == -1) {
            throw new RconException("RCON autentizace selhala - špatné heslo.");
        }
    }

    private RconPacket sendPacket(Socket socket, int type, String payload) throws IOException {
        int requestId = requestIdSeq.getAndIncrement();
        writePacket(socket.getOutputStream(), requestId, type, payload);
        return readPacket(socket.getInputStream());
    }

    private void writePacket(OutputStream out, int requestId, int type, String payload) throws IOException {
        byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
        int bodyLength = 4 + 4 + payloadBytes.length + 2;

        ByteBuffer buffer = ByteBuffer.allocate(4 + bodyLength).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(bodyLength);
        buffer.putInt(requestId);
        buffer.putInt(type);
        buffer.put(payloadBytes);
        buffer.put((byte) 0);
        buffer.put((byte) 0);

        out.write(buffer.array());
        out.flush();
    }

    private RconPacket readPacket(InputStream in) throws IOException {
        int length = ByteBuffer.wrap(readExactly(in, 4)).order(ByteOrder.LITTLE_ENDIAN).getInt();
        byte[] body = readExactly(in, length);

        ByteBuffer buffer = ByteBuffer.wrap(body).order(ByteOrder.LITTLE_ENDIAN);
        int requestId = buffer.getInt();
        int type = buffer.getInt();
        int payloadLength = Math.max(length - 4 - 4 - 2, 0);
        byte[] payloadBytes = new byte[payloadLength];
        buffer.get(payloadBytes);

        return new RconPacket(requestId, type, new String(payloadBytes, StandardCharsets.UTF_8));
    }

    private byte[] readExactly(InputStream in, int count) throws IOException {
        byte[] buf = new byte[count];
        int offset = 0;
        while (offset < count) {
            int read = in.read(buf, offset, count - offset);
            if (read == -1) {
                throw new EOFException("Spojení bylo ukončeno dřív, než dorazila celá RCON odpověď.");
            }
            offset += read;
        }
        return buf;
    }

    private record RconPacket(int requestId, int type, String payload) {
    }

    public static class RconException extends RuntimeException {
        public RconException(String message) {
            super(message);
        }

        public RconException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
