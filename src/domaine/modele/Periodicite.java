package domaine.modele;

public enum Periodicite {
    HEBDOMADAIRE("Hebdomadaire"), MENSUELLE("Mensuelle");

    private final String libelle;

    Periodicite(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
