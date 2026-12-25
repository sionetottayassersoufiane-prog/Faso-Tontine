package domaine.port;

import domaine.modele.TraceOrdre;
import java.util.List;

public interface JournalOrdre {
    void ajouter(TraceOrdre trace);

    List<TraceOrdre> deLaTontine(long tontineId);
}
