package domaine.modele;

public enum TypeOperation {
    COTISATION("Cotisation"), PENALITE("Pénalité"), REGLEMENT_PENALITE("Règlement de pénalité"),
    VERSEMENT("Versement"), CORRECTION("Correction");

    private final String libelle;

    TypeOperation(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
