package domaine.modele;

import java.time.LocalDateTime;

public record Compte(String telephone, String empreintePin, int echecs, LocalDateTime bloqueJusqua) {
}
