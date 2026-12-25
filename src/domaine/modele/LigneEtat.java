package domaine.modele;

public record LigneEtat(Membre membre, StatutCotisation statut, long penalite, Long operationId) {
}
