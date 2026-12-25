package entree;

import static entree.Html.*;

import domaine.modele.Membre;
import domaine.modele.Role;
import domaine.modele.Tontine;
import java.time.format.DateTimeFormatter;

final class Gabarit {
    private static final String MARQUE = "<a class=\"marque\" href=\"/\"><img src=\"/logo.svg\" "
            + "alt=\"Faso Tontine\" width=\"150\" height=\"47\"></a>";
    private static final String MARQUE_CLAIRE = "<a class=\"marque\" href=\"/\"><img src=\"/logo-clair.svg\" "
            + "alt=\"Faso Tontine\" width=\"165\" height=\"52\"></a>";

    String formulaire(Echange ctx, String action, String classe, String contenu) {
        return "<form method=\"post\" action=\"" + e(action) + "\" class=\"" + classe + "\">"
                + cache("csrf", ctx.session().csrf()) + cache("retour", ctx.adresseCourante()) + contenu
                + "</form>";
    }

    String formulaireFichier(Echange ctx, String action, String contenu) {
        return formulaire(ctx, action, "", contenu)
                .replaceFirst("method=\"post\"", "method=\"post\" enctype=\"multipart/form-data\"");
    }

    void page(Echange ctx, String titre, String corps) {
        page(ctx, titre, "", corps);
    }

    void pageTontine(Echange ctx, Tontine t, Membre moi, String onglet, String corps) {
        String base = "/t/" + t.id() + "/";
        boolean bureau = moi.role() != Role.MEMBRE;
        String menu = "<p class=\"rubrique\">" + e(t.nom()) + "</p>"
                + lien(base, "apercu", "Vue d'ensemble", onglet) + lien(base, "membres", "Membres", onglet)
                + lien(base, "cotisations", "Cotisations", onglet) + lien(base, "calendrier", "Calendrier", onglet)
                + si(bureau, lien(base, "operations", "Opérations", onglet))
                + si(bureau, lien(base, "notifications", "Messages", onglet))
                + lien(base, "moi/recus", "Mes reçus", onglet)
                + si(moi.role() == Role.PRESIDENTE, lien(base, "verification", "Vérifier un paiement", onglet))
                + lien(base, "moi", "Mon espace", onglet);
        String entete = "<div class=\"entete\"><div><h1>" + e(t.nom()) + "</h1><p>" + e(fcfa(t.montant()))
                + " · " + e(t.periodicite().libelle()) + " · début le "
                + t.dateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + "</p></div><span class=\"badge\">Vous : " + e(moi.titre()) + "</span></div>";
        page(ctx, t.nom(), menu, entete + corps);
    }

    private void page(Echange ctx, String titre, String menuTontine, String corps) {
        boolean connecte = ctx.session().lire("telephone") != null;
        String succes = ctx.session().retirer("succes");
        String erreur = ctx.session().retirer("erreur");
        String messages = si(succes != null, "<p class=\"alerte ok\" role=\"status\">" + e(succes) + "</p>")
                + si(erreur != null, "<p class=\"alerte ko\" role=\"alert\">" + e(erreur) + "</p>");
        String chemin = ctx.chemin();
        String structure;
        if (connecte) {
            structure = "<div class=\"coque\"><aside>" + MARQUE_CLAIRE
                    + "<input type=\"checkbox\" id=\"menu\" aria-label=\"Afficher le menu\">"
                    + "<label for=\"menu\" class=\"bascule\">" + Icones.de("menu") + "Menu</label><nav>"
                    + principal("/", "Mes tontines", chemin) + principal("/ussd", "Menu USSD", chemin)
                    + menuTontine + "</nav>"
                    + formulaire(ctx, "/deconnexion", "sortie", bouton("Se déconnecter", "discret"))
                    + "</aside><main>" + messages + corps + "</main></div>";
        } else if (chemin.equals("/connexion")) {
            structure = "<main class=\"entree\">" + corps + "<div class=\"flottant\">" + messages + "</div></main>";
        } else {
            structure = "<header>" + MARQUE + "<a href=\"/connexion\">Se connecter</a></header><main>"
                    + messages + corps + "</main>";
        }
        ctx.html("""
                <!DOCTYPE html>
                <html lang="fr">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s · FasoTontine</title>
                <link rel="icon" type="image/svg+xml" href="/favicon.svg">
                <link rel="stylesheet" href="/style.css">
                </head>
                <body>
                %s
                </body>
                </html>
                """.formatted(e(titre), structure));
    }

    private static String principal(String cible, String libelle, String chemin) {
        return "<a class=\"" + si(cible.equals(chemin), "actif") + "\" href=\"" + cible + "\">"
                + Icones.de(cible.equals("/") ? "accueil" : "ussd") + libelle + "</a>";
    }

    private static String lien(String base, String cible, String libelle, String onglet) {
        return "<a class=\"" + si(cible.equals(onglet), "actif") + "\" href=\"" + base + cible + "\">"
                + Icones.de(cible) + libelle + "</a>";
    }
}
