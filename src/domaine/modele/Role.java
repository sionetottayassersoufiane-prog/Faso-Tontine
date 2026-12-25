package domaine.modele;

public enum Role {
    PRESIDENTE("Président", "Présidente"), TRESORIER("Trésorier", "Trésorière"), MEMBRE("Membre", "Membre");

    private final String masculin;
    private final String feminin;

    Role(String masculin, String feminin) {
        this.masculin = masculin;
        this.feminin = feminin;
    }

    public String libelle(Sexe sexe) {
        return sexe == Sexe.HOMME ? masculin : feminin;
    }

    public String libelle() {
        return masculin.equals(feminin) ? masculin : masculin + " ou " + feminin.toLowerCase(java.util.Locale.FRENCH);
    }
}
