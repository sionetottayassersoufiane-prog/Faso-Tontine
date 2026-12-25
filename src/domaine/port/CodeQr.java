package domaine.port;

import java.util.Optional;

public interface CodeQr {
    boolean[][] matrice(String contenu);

    Optional<String> lire(byte[] image);
}
