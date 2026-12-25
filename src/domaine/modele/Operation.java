package domaine.modele;

import java.time.LocalDateTime;

public record Operation(long id, long tontineId, long membreId, int periode, TypeOperation type, long montant,
                        LocalDateTime date, long auteurId, Long origineId, String motif,
                        String reference) {
}
