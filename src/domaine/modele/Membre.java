package domaine.modele;

public record Membre(long id, long tontineId, String nom, String telephone, Role role, boolean actif,
                     String canal, String email, Sexe sexe) {
    private static final String MASQUE = "Masqué";

    public Membre {
        if (nom == null || nom.isBlank() || nom.length() > 60) {
            throw new RegleViolee("F1", "Le nom du membre est obligatoire (60 caractères au plus).");
        }
        if (sexe == null) {
            throw new RegleViolee("F1", "Précisez le sexe du membre.");
        }
        telephone = MASQUE.equals(telephone) ? MASQUE : Telephone.valider(telephone);
        email = email == null ? "" : email.trim();
    }

    public String titre() {
        return role.libelle(sexe);
    }

    public Membre masque() {
        return new Membre(id, tontineId, nom, MASQUE, role, actif, canal, "", sexe);
    }

    public Membre avecIdentite(String nouveauNom, String nouveauTelephone) {
        return new Membre(id, tontineId, nouveauNom, nouveauTelephone, role, actif, canal, email, sexe);
    }

    public Membre avecRole(Role nouveau) {
        return new Membre(id, tontineId, nom, telephone, nouveau, actif, canal, email, sexe);
    }

    public Membre avecSexe(Sexe nouveau) {
        return new Membre(id, tontineId, nom, telephone, role, actif, canal, email, nouveau);
    }

    public Membre desactive() {
        return new Membre(id, tontineId, nom, telephone, role, false, canal, email, sexe);
    }

    public Membre avecPreference(String nouveauCanal, String nouvelEmail) {
        return new Membre(id, tontineId, nom, telephone, role, actif, nouveauCanal, nouvelEmail, sexe);
    }
}
