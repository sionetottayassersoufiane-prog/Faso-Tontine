package domaine.port;

import domaine.modele.Operation;
import java.util.List;

public interface DepotOperations {
    Operation ajouter(Operation operation);

    List<Operation> deLaTontine(long tontineId);
}
