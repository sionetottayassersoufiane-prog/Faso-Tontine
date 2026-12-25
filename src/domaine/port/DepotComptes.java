package domaine.port;

import domaine.modele.Compte;
import java.util.Optional;

public interface DepotComptes {
    Optional<Compte> trouver(String telephone);

    void enregistrer(Compte compte);
}
