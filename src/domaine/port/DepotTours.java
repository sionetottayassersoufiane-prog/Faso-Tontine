package domaine.port;

import domaine.modele.Tour;
import java.util.List;

public interface DepotTours {
    void remplacer(long tontineId, List<Tour> tours);

    List<Tour> deLaTontine(long tontineId);
}
