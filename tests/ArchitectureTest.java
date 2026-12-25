package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private static final Pattern IMPORT = Pattern.compile("(?m)^import\\s+(?:static\\s+)?([\\w.]+)");

    @Test
    void leCoeurNImporteNiAdaptateurNiTechniqueExterne() throws IOException {
        try (Stream<Path> fichiers = Files.walk(Path.of("src/domaine"))) {
            List<String> interdits = fichiers.filter(f -> f.toString().endsWith(".java"))
                    .flatMap(ArchitectureTest::imports)
                    .filter(i -> !i.startsWith("domaine.")
                            && !i.startsWith("java.time.") && !i.startsWith("java.util."))
                    .toList();
            assertEquals(List.of(), interdits);
        }
    }

    private static Stream<String> imports(Path fichier) {
        try {
            return IMPORT.matcher(Files.readString(fichier, StandardCharsets.UTF_8)).results()
                    .map(r -> r.group(1));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
