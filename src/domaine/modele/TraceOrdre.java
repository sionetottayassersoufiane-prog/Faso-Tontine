package domaine.modele;

import java.time.LocalDateTime;

public record TraceOrdre(long tontineId, long auteurId, LocalDateTime date, String description) {
}
