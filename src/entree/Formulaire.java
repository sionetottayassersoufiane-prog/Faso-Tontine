package entree;

import domaine.modele.AccesRefuse;
import domaine.modele.RegleViolee;

final class Formulaire {
    private Formulaire() {
    }

    static String texte(Echange ctx, String nom) {
        String valeur = ctx.formParam(nom);
        return valeur == null ? "" : valeur.trim();
    }

    static long entier(Echange ctx, String nom) {
        return nombre(texte(ctx, nom));
    }

    static long nombre(String texte) {
        try {
            return Long.parseLong(texte);
        } catch (NumberFormatException e) {
            throw new RegleViolee("F1", "Saisissez un nombre valide.");
        }
    }

    static String retour(Echange ctx) {
        String retour = texte(ctx, "retour");
        return retour.startsWith("/") && !retour.startsWith("//") && retour.matches("[a-zA-Z0-9/?=&_%+.-]+")
                ? retour : "/";
    }

    static String telephoneConnecte(Echange ctx) {
        String telephone = ctx.session().lire("telephone");
        if (telephone == null) {
            throw new AccesRefuse("F4", "Connectez-vous d'abord.");
        }
        return telephone;
    }

    static void succes(Echange ctx, String message, String destination) {
        ctx.session().ecrire("succes", message);
        ctx.redirect(destination);
    }
}
