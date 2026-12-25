package entree;

import static entree.Formulaire.*;
import static entree.Html.*;

import demarrage.Services;
import domaine.modele.*;
import java.util.List;
import java.util.Optional;

final class PagesRecus {
    private final Services s;
    private final Gabarit g;
    private final PagesTontine tontine;

    PagesRecus(Services s, Gabarit g) {
        this.s = s;
        this.g = g;
        this.tontine = new PagesTontine(s, g);
    }

    void installer(Serveur app) {
        app.get("/t/{id}/moi/recus", this::liste);
        app.get("/t/{id}/recus/{recu}", this::apercu);
        app.get("/t/{id}/recus/{recu}/pdf", this::telecharger);
        app.get("/t/{id}/verification", ctx -> verification(ctx, ""));
        app.post("/t/{id}/verification", this::verifier);
    }

    static String lien(long tontineId, long recuId, String libelle) {
        return "<a class=\"action\" href=\"/t/" + tontineId + "/recus/" + recuId + "\">" + e(libelle) + "</a>";
    }

    private static String pdf(Recu r) {
        return "<a class=\"action plein\" href=\"/t/" + r.tontineId() + "/recus/" + r.id()
                + "/pdf\">Télécharger le PDF</a>";
    }

    private static String etat(RecuConsulte c) {
        return "<span class=\"pastille " + (c.annule() ? "en_retard" : "paye") + "\">" + e(c.etat()) + "</span>";
    }

    private static String nature(Recu r) {
        return r.nature().libelle();
    }

    private void liste(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        List<RecuConsulte> recus = s.recus().mesRecus(t.id(), moi.id());
        String lignes = chaque(recus, c -> "<tr><td>" + e(c.recu().numero()) + "</td><td>" + date(c.recu().paiement())
                + "</td><td>" + e(nature(c.recu())) + "</td><td>" + c.recu().periode() + "</td><td>"
                + e(fcfa(c.recu().montant())) + "</td><td>" + etat(c) + "</td><td>"
                + lien(t.id(), c.recu().id(), "Voir") + " " + pdf(c.recu()) + "</td></tr>");
        g.pageTontine(ctx, t, moi, "moi/recus", "<h2>Mes reçus</h2>" + (recus.isEmpty()
                ? "<div class=\"carte vide\"><h2>Aucun reçu pour l'instant</h2><p class=\"doux\">Un reçu apparaît ici "
                + "dès qu'une de vos cotisations ou pénalités est enregistrée.</p></div>"
                : tableau("Numéro|Date|Nature|Période|Montant|État|Actions", lignes)));
    }

    private void apercu(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        RecuConsulte c = s.recus().consulter(t.id(), moi.id(), nombre(ctx.pathParam("recu")));
        Recu r = c.recu();
        g.pageTontine(ctx, t, moi, "moi/recus", "<article class=\"carte recu\">"
                + "<img src=\"/logo.svg\" alt=\"Faso Tontine\" width=\"190\" height=\"60\">"
                + "<h2>Reçu de paiement</h2>" + etat(c) + "<p class=\"montant\">" + e(fcfa(r.montant())) + "</p>"
                + "<div class=\"paire\">" + details(r) + "<div class=\"preuve\">" + qr(r.contenuQr())
                + "<p class=\"doux\">Code de vérification</p><p class=\"code\">" + e(r.code()) + "</p></div></div>"
                + "<p class=\"doux contexte\">" + (r.mobile()
                ? "Paiement simulé : aucun argent réel n'a été débité."
                : "Encaissement déclaré par le bureau de la tontine.") + "</p><div class=\"ligne centre\">" + pdf(r)
                + "</div><p class=\"doux\">Pour imprimer cette page : Ctrl + P.</p></article>");
    }

    private static String details(Recu r) {
        return "<dl><dt>Numéro</dt><dd>" + e(r.numero()) + "</dd><dt>Membre</dt><dd>" + e(r.membre())
                + "</dd><dt>Téléphone</dt><dd>" + e(r.telephoneMasque()) + "</dd><dt>Tontine</dt><dd>" + e(r.tontine())
                + "</dd><dt>Nature</dt><dd>" + e(nature(r)) + "</dd><dt>Période</dt><dd>" + r.periode() + " sur "
                + r.periodes() + "</dd><dt>Mode</dt><dd>" + e(r.mode()) + "</dd><dt>Référence</dt><dd>"
                + e(r.reference().isEmpty() ? "Sans référence" : r.reference()) + "</dd><dt>Date</dt><dd>"
                + date(r.paiement()) + "</dd>" + si(r.penaliteDue() > 0,
                "<dt>Pénalité due, non incluse</dt><dd>" + e(fcfa(r.penaliteDue())) + "</dd>") + "</dl>";
    }

    private String qr(String contenu) {
        boolean[][] matrice = s.qr().matrice(contenu);
        StringBuilder trace = new StringBuilder();
        for (int y = 0; y < matrice.length; y++) {
            for (int x = 0; x < matrice.length; x++) {
                if (matrice[y][x]) {
                    trace.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
                }
            }
        }
        return "<svg class=\"qr\" viewBox=\"0 0 " + matrice.length + " " + matrice.length + "\" role=\"img\" "
                + "aria-label=\"QR code de vérification\" shape-rendering=\"crispEdges\"><rect width=\"100%\" "
                + "height=\"100%\" fill=\"#fff\"/><path fill=\"#000\" d=\"" + trace + "\"/></svg>";
    }

    private void telecharger(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        RecuConsulte c = s.recus().consulter(moi.tontineId(), moi.id(), nombre(ctx.pathParam("recu")));
        ctx.fichierJoint("application/pdf", "FasoTontine_Recu_" + c.recu().numero() + ".pdf", s.rendu().pdf(c));
    }

    private void verifier(Echange ctx) {
        Membre moi = tontine.moi(ctx);
        if (moi.role() != Role.PRESIDENTE) {
            throw new AccesRefuse("RG09", "Action réservée à la présidence.");
        }
        String saisie = texte(ctx, "code");
        if (ctx.envoiTropGros()) {
            throw new RegleViolee("F1", "Image trop lourde (12 Mo au plus).");
        }
        byte[] image = ctx.fichier("image");
        if (image != null) {
            saisie = s.qr().lire(image).orElseThrow(() -> new RegleViolee("F1",
                    "Aucun QR code lisible sur cette image. Rapprochez-vous, évitez les reflets, ou saisissez le code."));
        } else if (saisie.isEmpty()) {
            throw new RegleViolee("F1", "Saisissez le code du reçu ou choisissez une image.");
        }
        Optional<RecuConsulte> resultat = s.recus().verifier(moi.tontineId(), moi.id(), saisie);
        verification(ctx, resultat.map(this::trouve).orElse("<section class=\"carte resultat non\"><h2>Reçu introuvable"
                + "</h2><p>Aucun reçu de cette tontine ne correspond. Vérifiez le code, et ne considérez pas ce "
                + "paiement comme prouvé.</p></section>"));
    }

    private String trouve(RecuConsulte c) {
        return "<section class=\"carte resultat " + (c.annule() ? "non" : "oui") + "\"><h2>" + e(c.etat()) + "</h2>"
                + "<p class=\"montant\">" + e(fcfa(c.recu().montant())) + "</p>"
                + si(c.annule(), "<p>Cette opération a été annulée par une correction : elle ne vaut plus paiement.</p>")
                + details(c.recu()) + "<p>" + lien(c.recu().tontineId(), c.recu().id(), "Ouvrir le reçu") + "</p>"
                + si(c.recu().mobile(), "<p class=\"doux\">Paiement simulé : aucun argent réel n'a été débité.</p>")
                + "</section>";
    }

    private void verification(Echange ctx, String resultat) {
        Membre moi = tontine.moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        if (moi.role() != Role.PRESIDENTE) {
            throw new AccesRefuse("RG09", "Action réservée à la présidence.");
        }
        String action = "/t/" + t.id() + "/verification";
        String photo = g.formulaireFichier(ctx, action, "<label>Photographier le QR code<input type=\"file\" "
                + "name=\"image\" accept=\"image/png,image/jpeg\" capture=\"environment\" required><small>Sur un "
                + "téléphone, l'appareil photo s'ouvre directement.</small></label>" + bouton("Vérifier la photo", ""));
        String image = g.formulaireFichier(ctx, action, "<label>Importer une image du QR code<input type=\"file\" "
                + "name=\"image\" accept=\"image/png,image/jpeg\" required><small>Capture d'écran ou photo JPG / PNG, "
                + "12 Mo au plus.</small></label>" + bouton("Vérifier l'image", "secondaire"));
        String code = g.formulaire(ctx, action, "", champ("Saisir le code de vérification",
                "name=\"code\" maxlength=\"60\" autocomplete=\"off\" placeholder=\"FT-XXXX-XXXX-XXXX\" required",
                "Le code est imprimé sous le QR code.") + bouton("Vérifier le code", ""));
        g.pageTontine(ctx, t, moi, "verification", "<h2>Vérifier un paiement</h2><p class=\"doux\">La réponse vient "
                + "des données du serveur, jamais du document présenté.</p>" + resultat
                + "<div class=\"grille\"><section class=\"carte\">" + code + "</section><section class=\"carte\">"
                + photo + "</section><section class=\"carte\">" + image + "</section></div>");
    }
}
