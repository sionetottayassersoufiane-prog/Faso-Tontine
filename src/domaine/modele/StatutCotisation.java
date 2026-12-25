package domaine.modele;

public enum StatutCotisation {
    A_JOUR("Payé"), PAYE_EN_RETARD("Payé en retard"), EN_ATTENTE("En attente"), EN_RETARD("En retard");

    private final String libelle;

    StatutCotisation(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
