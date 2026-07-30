package cz.qplay.api.server;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Čtení posledních N řádků z log souboru na hostu (typicky latest.log
 * herního serveru). Soubory jsou v praxi malé, takže se čte celý obsah a
 * chvost se drží ve frontě s omezenou kapacitou - žádné náhodné seekování
 * v souboru.
 * <p>
 * Dokud admin cestu k logu nevyplní (nebo soubor na daném hostu ještě
 * neexistuje), vrací se prázdný seznam místo chyby - to je očekávaný stav
 * čerstvě založeného serveru.
 */
@Component
public class LogTailService {

    public static final int DEFAULT_LINE_COUNT = 200;

    public List<String> tail(String path) {
        return tail(path, DEFAULT_LINE_COUNT);
    }

    public List<String> tail(String path, int lineCount) {
        if (path == null || path.isBlank()) {
            return List.of();
        }
        Path file = Path.of(path);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }

        Deque<String> window = new ArrayDeque<>(lineCount);
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (window.size() == lineCount) {
                    window.removeFirst();
                }
                window.addLast(line);
            }
        } catch (IOException e) {
            return List.of();
        }
        return List.copyOf(window);
    }
}
