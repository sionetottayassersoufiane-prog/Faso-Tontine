package entree;

import static entree.Html.*;

import demarrage.Services;
import domaine.modele.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public class PagesWeb {
    private final Services s;
    private final Gabarit g;
    private final PagesTontine pagesTontine;
    private final PagesOutils pagesOutils;
    private final PagesRecus pagesRecus;

    public PagesWeb(Services s, MenuUssd ussd) {
        this.s = s;
        this.g = new Gabarit();
        this.pagesTontine = new PagesTontine(s, g);
        this.pagesOutils = new PagesOutils(s, ussd, g);
        this.pagesRecus = new PagesRecus(s, g);
    }

    public void installer(Serveur app) {
        String style = lire("/style.css");
        app.avant(PagesWeb::protegerFormulaires);
        app.get("/style.css", ctx -> ctx.corpsReponse("text/css; charset=utf-8", style));
        for (String nom : new String[]{"/logo.svg", "/logo-clair.svg", "/favicon.svg"}) {
            String image = lire(nom);
            app.get(nom, ctx -> ctx.corpsReponse("image/svg+xml; charset=utf-8", image));
        }
        app.get("/connexion", this::connexion);
        app.post("/connexion", ctx -> ouvrirSession(ctx,
                s.auth().connecter(Formulaire.texte(ctx, "telephone"), Formulaire.texte(ctx, "pin"))));
        app.post("/compte", ctx -> {
            s.auth().creerCompte(Formulaire.texte(ctx, "telephone"), Formulaire.texte(ctx, "pin"));
            ouvrirSession(ctx, s.auth().connecter(Formulaire.texte(ctx, "telephone"), Formulaire.texte(ctx, "pin")));
        });
        app.post("/deconnexion", ctx -> {
            ctx.fermerSession();
            ctx.redirect("/connexion");
        });
        app.get("/", pagesTontine::accueil);
        pagesTontine.installer(app);
        pagesOutils.installer(app);
        pagesRecus.installer(app);
    }

    public void erreur(Echange ctx, RegleViolee e) {
        ctx.session().ecrire("erreur", e.getMessage());
        String retour = Formulaire.retour(ctx);
        boolean boucle = ctx.methode().equals("GET");
        if (boucle && ctx.session().lire("telephone") == null) {
            ctx.redirect("/connexion");
            return;
        }
        ctx.redirect(boucle ? "/" : retour);
    }

    private void connexion(Echange ctx) {
        String telephone = champ("Numéro de téléphone", "name=\"telephone\" inputmode=\"numeric\" maxlength=\"8\" "
                + "placeholder=\"8 chiffres\" required");
        String pin = "name=\"pin\" type=\"password\" inputmode=\"numeric\" maxlength=\"4\" "
                + "placeholder=\"4 chiffres\" required";
        g.page(ctx, "Connexion", "<section class=\"vitrine\"><img class=\"logo\" src=\"/logo.svg\" "
                + "alt=\"Faso Tontine\" width=\"230\" height=\"72\"><div><h1>La tontine,<br><em>sans litige.</em></h1>"
                + "<p class=\"chapeau\">Cotisez, suivez et vérifiez. Chaque franc est noté, signé et visible par les "
                + "membres.</p></div><ul class=\"atouts\">"
                + atout("membres", "Cotisations suivies", "Qui a payé, qui est en retard, période par période.")
                + atout("calendrier", "Tour de rôle public", "Tirage au sort ou ordre choisi, avec son historique.")
                + atout("verifier", "Reçus vérifiables", "PDF avec QR code, contrôlé par la présidence.")
                + atout("ussd", "Sans smartphone aussi", "Solde et paiement depuis un menu USSD.")
                + "</ul></section><section class=\"acces\"><div class=\"carte\">"
                + "<input type=\"radio\" name=\"volet\" id=\"volet-connexion\" checked>"
                + "<input type=\"radio\" name=\"volet\" id=\"volet-compte\">"
                + "<div class=\"volets\"><label for=\"volet-connexion\">Se connecter</label>"
                + "<label for=\"volet-compte\">Première connexion</label></div>"
                + "<div class=\"volet connexion\"><h2>Heureux de vous revoir</h2>"
                + g.formulaire(ctx, "/connexion", "", telephone + champ("Code PIN", pin)
                + bouton("Se connecter", "large"))
                + "</div><div class=\"volet compte\"><h2>Créez votre code PIN</h2>"
                + "<p class=\"doux\">Pour créer une tontine, ou si vous avez été inscrit sans code PIN.</p>"
                + g.formulaire(ctx, "/compte", "", telephone + champ("Choisissez un code PIN", pin,
                "Vous le saisirez à chaque connexion et sur le menu USSD.")
                + bouton("Créer mon compte", "large"))
                + "</div></div><p class=\"doux mention\"><a href=\"/ussd\">Ouvrir le menu USSD</a><br>Paiements Mobile "
                + "Money et SMS simulés : aucun argent réel n'est débité.</p></section>");
    }

    private static String atout(String icone, String titre, String texte) {
        return "<li>" + Icones.de(icone) + "<strong>" + e(titre) + "</strong><span>" + e(texte) + "</span></li>";
    }

    private static void ouvrirSession(Echange ctx, String telephone) {
        ctx.renouvelerSession();
        ctx.session().ecrire("telephone", telephone);
        ctx.redirect("/");
    }

    private static void protegerFormulaires(Echange ctx) {
        if (ctx.chemin().startsWith("/api/") || !ctx.methode().equals("POST")) {
            return;
        }
        if (!ctx.session().csrf().equals(ctx.formParam("csrf"))) {
            throw new Serveur.Interruption();
        }
    }

    private static String lire(String ressource) {
        try (InputStream flux = PagesWeb.class.getResourceAsStream(ressource)) {
            return new String(flux.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
