package domaine.port;

import domaine.modele.Tontine;
import java.util.List;
import java.util.Optional;

public interface DepotTontines {
    Tontine creer(Tontine tontine);

    Optional<Tontine> trouver(long id);

    List<Tontine> toutes();

    void verrouiller(long id);
}
