package domaine.modele;

import java.time.LocalDateTime;

public record LigneCalendrier(int periode, LocalDateTime date, Membre beneficiaire, boolean versee) {
}
