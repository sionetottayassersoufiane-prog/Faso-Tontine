package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CloisonnementAdaptateursTest {
    @Test
    void lesAdaptateursEntrantsIgnorentLesSortants() throws IOException {
        assertEquals(List.of(), fautifs("entree", "sortie"));
    }

    @Test
    void lesAdaptateursSortantsIgnorentLesEntrants() throws IOException {
        assertEquals(List.of(), fautifs("sortie", "entree"));
    }

    private static List<Path> fautifs(String dossier, String interdit) throws IOException {
        try (Stream<Path> fichiers = Files.walk(Path.of("src", dossier))) {
            return fichiers.filter(f -> f.toString().endsWith(".java"))
                    .filter(f -> contient(f, "import " + interdit + "."))
                    .toList();
        }
    }

    private static boolean contient(Path fichier, String texte) {
        try {
            return Files.readString(fichier, StandardCharsets.UTF_8).contains(texte);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
