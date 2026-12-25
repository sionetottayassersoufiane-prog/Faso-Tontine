package domaine.modele;

import java.time.LocalDateTime;

public record Message(long id, String cle, long membreId, TypeMessage type, String texte, StatutMessage statut,
                      int tentatives, String canalUtilise, LocalDateTime creeLe) {
    public Message apresEssai(StatutMessage nouveau, String canal) {
        return new Message(id, cle, membreId, type, texte, nouveau, tentatives + 1, canal, creeLe);
    }
}
