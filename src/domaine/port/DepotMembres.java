package domaine.port;

import domaine.modele.Membre;
import java.util.List;
import java.util.Optional;

public interface DepotMembres {
    Membre ajouter(Membre membre);

    void modifier(Membre membre);

    Optional<Membre> trouver(long id);

    List<Membre> deLaTontine(long tontineId);

    List<Membre> parTelephone(String telephone);
}
