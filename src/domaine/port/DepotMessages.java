package domaine.port;

import domaine.modele.Message;
import java.util.List;

public interface DepotMessages {
    boolean ajouterSiAbsent(Message message);

    List<Message> reserverEnAttente(int limite);

    void modifier(Message message);

    List<Message> recents(long tontineId, int limite);
}
