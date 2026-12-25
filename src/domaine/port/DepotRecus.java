package domaine.port;

import domaine.modele.Recu;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DepotRecus {
    Recu ajouter(Recu recu);

    Optional<Recu> trouver(long id);

    Optional<Recu> parOperation(long operationId);

    Optional<Recu> parCode(String code);

    Optional<Recu> parJeton(String jeton);

    List<Recu> duMembre(long membreId);

    void tracerVerification(long tontineId, long acteurId, Long recuId, String resultat, LocalDateTime date);

    int echecsDepuis(long acteurId, LocalDateTime depuis);
}
