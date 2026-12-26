package entree;

import static entree.Formulaire.*;
import static entree.Html.*;
import static entree.PagesTontine.page;

import demarrage.Services;
import domaine.modele.*;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

final class PagesOutils {
    private final Services s;
    private final MenuUssd ussd;
    private final Gabarit g;
    private final PagesTontine tontine;

    PagesOutils(Services s, MenuUssd ussd, Gabarit g) {
        this.s = s;
        this.ussd = ussd;
        this.g = g;
        this.tontine = new PagesTontine(s, g);
    }

    void installer(Serveur app) {
        app.get("/t/{id}/notifications", this::notifications);
        app.post("/t/{id}/notifications/envoyer", ctx -> {
            Membre moi = tontine.moi(ctx);
            s.notifications().historique(moi.tontineId(), moi.id());
            int prepares = s.notifications().programmerEcheances();
            int envoyes = s.notifications().traiterFile();
            succes(ctx, prepares + " message(s) préparé(s), " + envoyes + " envoyé(s).", page(ctx, "notifications"));
        });
        app.post("/t/{id}/notifications/renvoyer", ctx -> {
            Membre moi = tontine.moi(ctx);
            s.notifications().renvoyer(moi.tontineId(), moi.id(), entier(ctx, "message"));
            int envoyes = s.notifications().traiterFile();
            succes(ctx, envoyes > 0 ? "Message renvoyé." : "Nouvel essai programmé.", page(ctx, "notifications"));
        });
        app.get("/t/{id}/moi", this::monEspace);
        app.post("/t/{id}/moi", ctx -> {
            String canal = texte(ctx, "canal");
            if (!s.notifications().canauxDisponibles().contains(canal)) {
                throw new RegleViolee("F6", "Canal inconnu.");
            }
            s.tontines().choisirCanal(tontine.moi(ctx).id(), canal, texte(ctx, "email"));
            succes(ctx, "Préférence enregistrée.", page(ctx, "moi"));
        });
        app.post("/t/{id}/profil", ctx -> {
            Sexe sexe = "HOMME".equals(texte(ctx, "sexe")) ? Sexe.HOMME : Sexe.FEMME;
            s.tontines().choisirSexe(tontine.moi(ctx).id(), sexe);
            succes(ctx, "Profil enregistré.", page(ctx, "moi"));
        });
        app.post("/t/{id}/pin", ctx -> {
            s.auth().changerPin(telephoneConnecte(ctx), texte(ctx, "ancien"), texte(ctx, "nouveau"));
            succes(ctx, "Code PIN modifié.", page(ctx, "moi"));
        });
        app.get("/ussd", this::simulateur);
        app.post("/ussd", ctx -> {
            String identifiant = ctx.session().lire("ussdId");
            if (identifiant == null || MenuUssd.CODE.equals(texte(ctx, "saisie"))) {
                identifiant = UUID.randomUUID().toString();
                ctx.session().ecrire("ussdId", identifiant);
            }
            ctx.session().ecrire("ussdTelephone", texte(ctx, "telephone"));
            ctx.session().ecrire("ussdReponse",
                    ussd.traiter(identifiant, texte(ctx, "telephone"), texte(ctx, "saisie")));
            ctx.redirect("/ussd");
        });
    }

    private void notifications(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        Map<Long, String> noms = s.tontines().membres(t.id(), moi.id()).stream()
                .collect(Collectors.toMap(Membre::id, Membre::nom));
        String lignes = chaque(s.notifications().historique(t.id(), moi.id()), x -> "<tr><td>" + date(x.creeLe())
                + "</td><td>" + e(noms.get(x.membreId())) + "</td><td>" + x.type() + "</td><td>" + e(x.texte())
                + "</td><td>" + e(x.canalUtilise()) + "</td><td>" + x.tentatives() + "</td><td>" + x.statut()
                + si(x.statut() == StatutMessage.ECHEC, " " + g.formulaire(ctx, "/t/" + t.id()
                + "/notifications/renvoyer", "", cache("message", x.id()) + bouton("Renvoyer", "secondaire")))
                + "</td></tr>");
        g.pageTontine(ctx, t, moi, "notifications",
                g.formulaire(ctx, "/t/" + t.id() + "/notifications/envoyer", "",
                        bouton("Préparer et envoyer maintenant", ""))
                        + tableau("Créé le|Membre|Type|Message|Canal|Essais|Statut", lignes));
    }

    private void monEspace(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        Solde solde = s.cotisations().solde(t.id(), moi.id());
        String canaux = chaque(s.notifications().canauxDisponibles(), c -> option(c, c, c.equals(moi.canal())));
        g.pageTontine(ctx, t, moi, "moi", "<div class=\"chiffres\">" + chiffre("Total cotisé", fcfa(solde.cotise()))
                + chiffre("Pénalités dues", fcfa(solde.penalitesDues()))
                + chiffre("Cagnotte reçue", fcfa(solde.recu())) + "</div><div class=\"grille\">"
                + "<section class=\"carte\"><h2>Mon profil</h2>" + g.formulaire(ctx, "/t/" + t.id() + "/profil", "",
                choixSexe("Sexe", moi.sexe()) + bouton("Enregistrer", ""))
                + "</section><section class=\"carte\"><h2>Mes messages</h2>" + g.formulaire(ctx, "/t/" + t.id() + "/moi",
                "", "<label>Canal préféré<select name=\"canal\">" + canaux + "</select></label>"
                        + champ("E-mail", "name=\"email\" type=\"email\" maxlength=\"120\" value=\"" + e(moi.email())
                        + "\"") + bouton("Enregistrer", ""))
                + "</section><section class=\"carte\"><h2>Changer mon code PIN</h2>"
                + g.formulaire(ctx, "/t/" + t.id() + "/pin", "",
                champ("Ancien code", "name=\"ancien\" type=\"password\" maxlength=\"4\" required")
                        + champ("Nouveau code", "name=\"nouveau\" type=\"password\" maxlength=\"4\" required")
                        + bouton("Changer", "secondaire")) + "</section></div><p><a class=\"action plein\" href=\"/t/" + t.id()
                + "/moi/recus\">Voir mes reçus</a></p>");
    }

    private void simulateur(Echange ctx) {
        MenuUssd.Reponse reponse = ctx.session().lire("ussdReponse");
        String telephone = ctx.session().lire("ussdTelephone");
        String ecran = reponse == null ? "Composez " + MenuUssd.CODE : reponse.texte();
        String saisie = reponse == null || reponse.fin() ? MenuUssd.CODE : "";
        g.page(ctx, "Simulateur USSD", "<div class=\"telephone\"><h1>Menu USSD</h1><pre>" + e(ecran) + "</pre>"
                + g.formulaire(ctx, "/ussd", "colonne",
                champ("Mon numéro de téléphone", "name=\"telephone\" maxlength=\"8\" value=\""
                        + e(telephone == null ? "" : telephone) + "\" required")
                        + champ("Saisie", "name=\"saisie\" autocomplete=\"off\" value=\"" + saisie + "\" required")
                        + bouton("Envoyer", "")) + "</div>");
    }
}
