package entree;

import static entree.Formulaire.*;
import static entree.Html.*;

import demarrage.Services;
import domaine.modele.*;
import domaine.service.Ecritures;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

final class PagesTontine {
    private final Services s;
    private final Gabarit g;

    PagesTontine(Services s, Gabarit g) {
        this.s = s;
        this.g = g;
    }

    void installer(Serveur app) {
        app.post("/tontines", this::creer);
        app.get("/t/{id}/apercu", this::apercu);
        app.get("/t/{id}/membres", this::membres);
        app.post("/t/{id}/membres", ctx -> {
            s.tontines().inscrire(id(ctx), moi(ctx).id(), texte(ctx, "nom"), texte(ctx, "telephone"), sexe(ctx),
                    role(ctx), texte(ctx, "pin"));
            succes(ctx, texte(ctx, "pin").isEmpty()
                    ? "Membre inscrit. S'il n'a pas encore de code PIN, il le créera par « Première connexion »."
                    : "Membre inscrit.", page(ctx, "membres"));
        });
        app.post("/t/{id}/membres/{membre}", ctx -> {
            s.tontines().modifier(id(ctx), moi(ctx).id(), nombre(ctx.pathParam("membre")), texte(ctx, "nom"),
                    texte(ctx, "telephone"), sexe(ctx), role(ctx));
            succes(ctx, "Membre modifié.", page(ctx, "membres"));
        });
        app.post("/t/{id}/membres/{membre}/desactiver", ctx -> {
            s.tontines().desactiver(id(ctx), moi(ctx).id(), nombre(ctx.pathParam("membre")));
            succes(ctx, "Membre désactivé.", page(ctx, "membres"));
        });
        app.get("/t/{id}/cotisations", this::cotisations);
        app.post("/t/{id}/cotisations", ctx -> {
            s.cotisations().enregistrer(id(ctx), moi(ctx).id(), entier(ctx, "membre"), (int) entier(ctx, "periode"),
                    texte(ctx, "mode"), texte(ctx, "reference"));
            succes(ctx, "Cotisation enregistrée. Le reçu vérifiable est prêt.", retour(ctx));
        });
        app.post("/t/{id}/relances", ctx -> {
            Membre moi = moi(ctx);
            int prepares = s.notifications().relancer(moi.tontineId(), moi.id(), (int) entier(ctx, "periode"));
            int envoyes = s.notifications().traiterFile();
            succes(ctx, prepares == 0 ? "Personne à relancer : tout le monde a payé ou a déjà été relancé aujourd'hui."
                    : prepares + " relance(s) préparée(s), " + envoyes + " message(s) envoyé(s).", retour(ctx));
        });
        app.post("/t/{id}/penalites", ctx -> {
            s.cotisations().reglerPenalite(id(ctx), moi(ctx).id(), entier(ctx, "membre"),
                    (int) entier(ctx, "periode"));
            succes(ctx, "Pénalité réglée.", retour(ctx));
        });
        app.get("/t/{id}/calendrier", this::calendrier);
        app.post("/t/{id}/tirage", ctx -> {
            s.tours().tirerAuSort(id(ctx), moi(ctx).id());
            succes(ctx, "Tirage au sort effectué.", page(ctx, "calendrier"));
        });
        app.post("/t/{id}/ordre", this::ordonner);
        app.post("/t/{id}/versements", ctx -> {
            s.tours().verser(id(ctx), moi(ctx).id(), (int) entier(ctx, "periode"));
            succes(ctx, "Cagnotte versée.", page(ctx, "calendrier"));
        });
        app.get("/t/{id}/operations", this::operations);
        app.post("/t/{id}/corrections", ctx -> {
            s.cotisations().corriger(id(ctx), moi(ctx).id(), entier(ctx, "operation"), texte(ctx, "motif"));
            succes(ctx, "Correction enregistrée.", page(ctx, "operations"));
        });
    }

    void accueil(Echange ctx) {
        String telephone = ctx.session().lire("telephone");
        if (telephone == null) {
            ctx.redirect("/connexion");
            return;
        }
        List<Membre> adhesions = s.tontines().adhesions(telephone);
        long cotise = 0;
        long penalites = 0;
        long recu = 0;
        StringBuilder cartes = new StringBuilder();
        for (Membre m : adhesions) {
            Tontine t = s.tontines().tontine(m.tontineId(), m.id());
            Solde solde = s.cotisations().solde(t.id(), m.id());
            cotise += solde.cotise();
            penalites += solde.penalitesDues();
            recu += solde.recu();
            cartes.append(carteTontine(t, m));
        }
        String demain = s.horloge().maintenant().toLocalDate().plusDays(1).toString();
        String formulaire = "<div class=\"paire\">"
                + champ("Votre nom complet", "name=\"nomPresidente\" maxlength=\"60\" required")
                + choixSexe("Vous êtes", null) + "</div>"
                + champ("Nom de la tontine", "name=\"nom\" maxlength=\"60\" required")
                + "<div class=\"paire\">"
                + champ("Cotisation (FCFA)", "name=\"montant\" type=\"number\" min=\"1\" required")
                + "<label>Périodicité<select name=\"periodicite\">"
                + chaque(List.of(Periodicite.values()), p -> option(p.name(), p.libelle(), false))
                + "</select></label>"
                + champ("Nombre maximal de membres",
                "name=\"maxMembres\" type=\"number\" min=\"2\" max=\"100\" value=\"12\" required")
                + champ("Date de la première échéance",
                "name=\"dateDebut\" type=\"date\" min=\"" + demain + "\" required")
                + "</div><p class=\"doux\">Les inscriptions restent ouvertes jusqu'à la veille de cette date.</p>"
                + bouton("Créer la tontine", "large");
        g.page(ctx, "Mes tontines", "<div class=\"entete\"><div><h1>Mes tontines</h1>"
                + "<p>Votre situation en un coup d'œil.</p></div></div><div class=\"chiffres\">"
                + chiffre("Tontines", String.valueOf(adhesions.size())) + chiffre("Total cotisé", fcfa(cotise))
                + chiffre("Pénalités dues", fcfa(penalites)) + chiffre("Cagnottes reçues", fcfa(recu))
                + "</div><div class=\"colonnes\"><section><div class=\"grille\">" + cartes + "</div>"
                + si(cartes.length() == 0, "<div class=\"carte vide\"><img src=\"/favicon.svg\" alt=\"\" width=\"116\" "
                + "height=\"80\"><h2>Aucune tontine pour l'instant</h2><p>Créez la vôtre avec le formulaire, "
                + "ou demandez à la personne qui préside de vous inscrire avec ce numéro.</p></div>")
                + "</section><section class=\"carte\"><h2>Créer une tontine</h2>"
                + g.formulaire(ctx, "/tontines", "", formulaire) + "</section></div>");
    }

    private String carteTontine(Tontine t, Membre m) {
        EtatPeriode etat = s.cotisations().etat(t.id(), m.id(), s.cotisations().periodeEnCours(t.id(), m.id()));
        long payes = payes(etat);
        return "<a class=\"carte tontine\" href=\"/t/" + t.id() + "/apercu\"><span class=\"badge\">" + e(m.titre())
                + "</span><h2>" + e(t.nom()) + "</h2><p class=\"montant\">" + e(fcfa(t.montant())) + "<small>"
                + e(t.periodicite().libelle()) + "</small></p>"
                + jauge(payes, etat.lignes().size(), "Période " + etat.periode() + " : " + payes + " sur "
                + etat.lignes().size() + " ont cotisé") + "</a>";
    }

    private void creer(Echange ctx) {
        LocalDate debut;
        try {
            debut = LocalDate.parse(texte(ctx, "dateDebut"));
        } catch (DateTimeParseException e) {
            throw new RegleViolee("F1", "Date invalide.");
        }
        Periodicite periodicite = "MENSUELLE".equals(texte(ctx, "periodicite"))
                ? Periodicite.MENSUELLE : Periodicite.HEBDOMADAIRE;
        Tontine t = s.tontines().creer(telephoneConnecte(ctx), texte(ctx, "nomPresidente"), sexe(ctx),
                texte(ctx, "nom"), entier(ctx, "montant"), periodicite, (int) entier(ctx, "maxMembres"), debut);
        succes(ctx, "Tontine créée. Inscrivez maintenant les membres.", "/t/" + t.id() + "/membres");
    }

    private void apercu(Echange ctx) {
        Membre moi = moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        int periode = s.cotisations().periodeEnCours(t.id(), moi.id());
        EtatPeriode etat = s.cotisations().etat(t.id(), moi.id(), periode);
        List<LigneCalendrier> calendrier = s.tours().calendrier(t.id(), moi.id());
        long beneficiaire = calendrier.stream().filter(l -> l.periode() == periode)
                .mapToLong(l -> l.beneficiaire().id()).findFirst().orElse(0);
        Solde solde = s.cotisations().solde(t.id(), moi.id());
        String monStatut = etat.lignes().stream().filter(l -> l.membre().id() == moi.id())
                .map(l -> "<span class=\"pastille " + l.statut().name().toLowerCase(Locale.ROOT) + "\">"
                        + e(l.statut().libelle()) + "</span>")
                .findFirst().orElse("");
        String monTour = calendrier.stream().filter(l -> l.beneficiaire().id() == moi.id())
                .map(l -> "Période " + l.periode() + ", le " + date(l.date())).findFirst().orElse("Pas encore fixé");
        String suivants = chaque(calendrier.stream().filter(l -> !l.versee()).limit(5).toList(),
                l -> "<li><b>" + l.periode() + "</b>" + personne(l.beneficiaire().nom()) + "<small>" + date(l.date())
                        + "</small></li>");
        long verses = calendrier.stream().filter(LigneCalendrier::versee).count();
        g.pageTontine(ctx, t, moi, "apercu", "<div class=\"chiffres\">"
                + chiffre("Période en cours", String.valueOf(periode)) + chiffre("Échéance", date(etat.echeance()))
                + chiffre("Cagnotte à réunir", fcfa(etat.attendu()))
                + chiffre("Mes pénalités", fcfa(solde.penalitesDues())) + "</div><div class=\"colonnes apercu\">"
                + "<section class=\"carte\"><h2>Le cercle de la période " + periode + "</h2>"
                + Cercle.dessiner(etat, beneficiaire)
                + "<ul class=\"legende\"><li class=\"a_jour\">Payé</li><li class=\"paye_en_retard\">Payé en retard</li>"
                + "<li class=\"en_attente\">En attente</li><li class=\"en_retard\">En retard</li>"
                + "<li class=\"tour\">Reçoit la cagnotte</li></ul></section><div>"
                + "<section class=\"carte\"><h2>Ma situation</h2><dl><dt>Cette période</dt><dd>" + monStatut
                + "</dd><dt>Mon tour</dt><dd>" + e(monTour) + "</dd><dt>Total cotisé</dt><dd>" + e(fcfa(solde.cotise()))
                + "</dd></dl></section><section class=\"carte\"><h2>Prochains bénéficiaires</h2>"
                + (suivants.isEmpty() ? "<p class=\"doux\">L'ordre des tours n'est pas encore fixé.</p>"
                : "<ol class=\"file\">" + suivants + "</ol>")
                + si(!calendrier.isEmpty(), jauge(verses, calendrier.size(),
                verses + " tour(s) versé(s) sur " + calendrier.size()))
                + "</section></div></div>");
    }

    private void membres(Echange ctx) {
        Membre moi = moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        boolean presidente = moi.role() == Role.PRESIDENTE;
        boolean ouvert = !s.tontines().cycleCommence(t.id(), moi.id());
        String base = "/t/" + t.id() + "/membres";
        String recherche = Optional.ofNullable(ctx.queryParam("q")).orElse("").trim();
        String motif = sansAccents(recherche);
        List<Membre> tous = s.tontines().membres(t.id(), moi.id());
        List<Membre> trouves = tous.stream()
                .filter(m -> sansAccents(m.nom() + " " + m.telephone()).contains(motif)).toList();
        boolean gerable = presidente && ouvert;
        String lignes = chaque(trouves, m -> {
            String edition = "<details><summary>Modifier</summary>"
                    + g.formulaire(ctx, base + "/" + m.id(), "colonne",
                    champ("Nom", "name=\"nom\" value=\"" + e(m.nom()) + "\" required")
                            + champ("Téléphone", "name=\"telephone\" value=\"" + e(m.telephone())
                            + "\" maxlength=\"8\" required")
                            + choixSexe("Sexe", m.sexe())
                            + "<label>Rôle<select name=\"role\">"
                            + chaque(List.of(Role.values()), r -> option(r.name(), r.libelle(m.sexe()), r == m.role()))
                            + "</select></label>" + bouton("Enregistrer", ""))
                    + si(m.role() != Role.PRESIDENTE,
                    "<details class=\"confirmer\"><summary>Désactiver</summary>"
                    + g.formulaire(ctx, base + "/" + m.id() + "/desactiver", "",
                    bouton("Confirmer la désactivation", "danger")) + "</details>")
                    + "</details>";
            return "<tr><td>" + personne(m.nom()) + "</td><td>" + e(m.telephone()) + "</td><td>"
                    + e(m.sexe().libelle()) + "</td><td>" + e(m.titre()) + "</td><td><span class=\"pastille "
                    + (m.actif() ? "a_jour\">Actif" : "en_retard\">Désactivé") + "</span></td>"
                    + si(gerable, "<td>" + si(m.actif(), edition) + "</td>") + "</tr>";
        });
        long actifs = tous.stream().filter(Membre::actif).count();
        String filtre = "<form method=\"get\" class=\"ligne\"><input type=\"search\" name=\"q\" value=\""
                + e(recherche) + "\" placeholder=\"Rechercher un nom ou un numéro\" aria-label=\"Rechercher\">"
                + bouton("Rechercher", "secondaire") + "</form>";
        String liste = "<section>" + filtre + jauge(actifs, t.maxMembres(), actifs + " membre(s) actif(s) sur "
                + t.maxMembres() + " places")
                + tableau(gerable ? "Membre|Téléphone|Sexe|Rôle|État|Action" : "Membre|Téléphone|Sexe|Rôle|État", lignes)
                + si(trouves.isEmpty(), "<p class=\"doux\">Aucun membre ne correspond.</p>") + "</section>";
        String inscription = "";
        if (presidente && !ouvert) {
            inscription = "<section class=\"carte\"><h2>Inscriptions closes</h2><p>Le cycle a commencé : la liste des "
                    + "membres ne change plus, pour que chacun reçoive la cagnotte une fois et une seule.</p></section>";
        } else if (presidente && actifs >= t.maxMembres()) {
            inscription = "<section class=\"carte\"><h2>Tontine complète</h2><p>Toutes les places sont prises.</p></section>";
        } else if (presidente) {
            inscription = "<section class=\"carte\"><h2>Inscrire un membre</h2>" + g.formulaire(ctx, base, "",
                    champ("Nom complet", "name=\"nom\" maxlength=\"60\" required")
                            + choixSexe("Sexe", null)
                            + champ("Téléphone", "name=\"telephone\" inputmode=\"numeric\" maxlength=\"8\" "
                            + "placeholder=\"8 chiffres\" required")
                            + "<label>Rôle<select name=\"role\">" + option("MEMBRE", "Membre", true)
                            + option("TRESORIER", Role.TRESORIER.libelle(), false) + "</select></label>"
                            + champ("Code PIN (facultatif)",
                            "name=\"pin\" inputmode=\"numeric\" maxlength=\"4\" placeholder=\"Laisser vide\"",
                            "Le PIN est le code secret à 4 chiffres pour se connecter. Laissez vide : le membre "
                                    + "choisira le sien avec « Première connexion ».")
                            + bouton("Inscrire", "large")) + "</section>";
        }
        g.pageTontine(ctx, t, moi, "membres", inscription.isEmpty() ? liste
                : "<div class=\"colonnes\">" + liste + inscription + "</div>");
    }

    private void cotisations(Echange ctx) {
        Membre moi = moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        boolean bureau = moi.role() != Role.MEMBRE;
        String demande = ctx.queryParam("periode");
        int periode = demande != null && demande.matches("[1-9][0-9]{0,2}") ? Integer.parseInt(demande)
                : s.cotisations().periodeEnCours(t.id(), moi.id());
        EtatPeriode etat = s.cotisations().etat(t.id(), moi.id(), periode);
        String lignes = chaque(etat.lignes(), l -> {
            String cibles = cache("membre", l.membre().id()) + cache("periode", periode);
            String actions = si(bureau && l.operationId() == null, g.formulaire(ctx, "/t/" + t.id() + "/cotisations", "",
                    cibles + "<select name=\"mode\" aria-label=\"Mode de paiement\">"
                            + option("ESPECES", "Espèces", true) + option("ORANGE_MONEY", "Orange Money", false)
                            + option("MOOV_MONEY", "Moov Money", false) + "</select>"
                            + "<input name=\"reference\" maxlength=\"50\" placeholder=\"Référence Mobile Money\">"
                            + bouton("Encaisser", "")))
                    + si(l.operationId() != null && (bureau || l.membre().id() == moi.id()),
                    recuDe(t, moi, l.membre().id(), l.operationId()))
                    + si(bureau && l.penalite() > 0, g.formulaire(ctx, "/t/" + t.id() + "/penalites", "",
                    cibles + bouton("Régler la pénalité", "secondaire")));
            return "<tr><td>" + personne(l.membre().nom()) + "</td><td><span class=\"pastille "
                    + l.statut().name().toLowerCase(Locale.ROOT) + "\">" + e(l.statut().libelle()) + "</span></td><td>"
                    + (l.penalite() > 0 ? e(fcfa(l.penalite())) : "—") + "</td><td>" + actions + "</td></tr>";
        });
        String cagnotte = etat.versee() ? "Versée" : etat.complete() ? "Prête" : "Incomplète";
        long payes = payes(etat);
        String periodes = "<div class=\"ligne\">"
                + si(periode > 1, "<a class=\"action\" href=\"?periode=" + (periode - 1) + "\">‹ Précédente</a>")
                + "<strong>Période " + periode + "</strong>"
                + si(periode < 999, "<a class=\"action\" href=\"?periode=" + (periode + 1) + "\">Suivante ›</a>")
                + "</div>";
        g.pageTontine(ctx, t, moi, "cotisations", periodes + "<div class=\"chiffres\">"
                + chiffre("Échéance", date(etat.echeance())) + chiffre("Collecté", fcfa(etat.collecte()))
                + chiffre("Attendu", fcfa(etat.attendu())) + chiffre("Cagnotte", cagnotte) + "</div>"
                + jauge(payes, etat.lignes().size(), payes + " cotisation(s) reçue(s) sur " + etat.lignes().size())
                + si(s.tours().calendrier(t.id(), moi.id()).isEmpty(), "<p class=\"alerte info\">Avant d'encaisser, "
                + "fixez l'ordre des tours dans l'onglet Calendrier.</p>")
                + si(bureau && !etat.versee() && payes < etat.lignes().size()
                && !s.tours().calendrier(t.id(), moi.id()).isEmpty(), g.formulaire(ctx, "/t/" + t.id() + "/relances",
                "", cache("periode", periode) + bouton("Relancer les " + (etat.lignes().size() - payes)
                + " qui n'ont pas payé", "secondaire")))
                + tableau("Membre|Statut|Pénalité|Action", lignes));
    }

    private String recuDe(Tontine t, Membre moi, long membreId, Long operationId) {
        if (operationId == null || (moi.role() != Role.PRESIDENTE && membreId != moi.id())) {
            return "";
        }
        return s.recus().deLOperation(operationId).map(r -> PagesRecus.lien(t.id(), r.id(), "Reçu")).orElse("");
    }

    private static long payes(EtatPeriode etat) {
        return etat.lignes().stream().filter(l -> l.operationId() != null).count();
    }

    private void calendrier(Echange ctx) {
        Membre moi = moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        boolean bureau = moi.role() != Role.MEMBRE;
        boolean presidente = moi.role() == Role.PRESIDENTE;
        String base = "/t/" + t.id();
        List<LigneCalendrier> calendrier = s.tours().calendrier(t.id(), moi.id());
        String lignes = chaque(calendrier, l -> "<tr><td>" + l.periode() + "</td><td>" + date(l.date()) + "</td><td>"
                + personne(l.beneficiaire().nom()) + "</td><td>"
                + (l.versee() ? "<span class=\"pastille a_jour\">Versé</span>"
                : bureau ? g.formulaire(ctx, base + "/versements", "",
                cache("periode", l.periode()) + bouton("Verser", "secondaire")) : "À venir")
                + "</td></tr>");
        List<Membre> actifs = s.tontines().membres(t.id(), moi.id()).stream().filter(Membre::actif).toList();
        StringBuilder rangs = new StringBuilder();
        for (int i = 0; i < actifs.size(); i++) {
            rangs.append(champ(actifs.get(i).nom(), "type=\"number\" name=\"rang" + actifs.get(i).id()
                    + "\" value=\"" + (i + 1) + "\" min=\"1\" required"));
        }
        String ordre = "<section class=\"carte\"><h2>Fixer l'ordre</h2><p>Possible uniquement avant le début du cycle.</p>"
                + g.formulaire(ctx, base + "/tirage", "", bouton("Tirer au sort", ""))
                + "<details><summary>Choisir l'ordre moi-même</summary>"
                + g.formulaire(ctx, base + "/ordre", "colonne", rangs + bouton("Enregistrer l'ordre", "secondaire"))
                + "</details></section>";
        String traces = chaque(s.tours().historiqueOrdre(t.id(), moi.id()),
                x -> "<li>" + date(x.date()) + " · " + e(x.description()) + "</li>");
        String historique = si(!traces.isEmpty(),
                "<details class=\"carte\"><summary>Historique de l'ordre</summary><ul>" + traces + "</ul></details>");
        String liste = "<section>" + (calendrier.isEmpty()
                ? "<p class=\"carte\">L'ordre des tours n'est pas encore fixé.</p>"
                : tableau("Période|Date|Bénéficiaire|Versement", lignes)) + historique + "</section>";
        boolean modifiable = presidente && !s.tontines().cycleCommence(t.id(), moi.id());
        g.pageTontine(ctx, t, moi, "calendrier",
                modifiable ? "<div class=\"colonnes\">" + liste + ordre + "</div>" : liste);
    }

    private void ordonner(Echange ctx) {
        Membre moi = moi(ctx);
        Map<Long, Long> rangs = new HashMap<>();
        for (Membre m : s.tontines().membres(moi.tontineId(), moi.id())) {
            if (m.actif()) {
                rangs.put(m.id(), entier(ctx, "rang" + m.id()));
            }
        }
        if (new HashSet<>(rangs.values()).size() != rangs.size()) {
            throw new RegleViolee("RG07", "Deux membres ont le même rang.");
        }
        List<Long> ordre = rangs.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).toList();
        s.tours().ordonner(moi.tontineId(), moi.id(), ordre);
        succes(ctx, "Ordre enregistré.", page(ctx, "calendrier"));
    }

    private void operations(Echange ctx) {
        Membre moi = moi(ctx);
        Tontine t = s.tontines().tontine(moi.tontineId(), moi.id());
        List<Operation> toutes = s.cotisations().journal(t.id(), moi.id());
        Set<Long> valides = Ecritures.valides(toutes).stream().map(Operation::id).collect(Collectors.toSet());
        Map<Long, String> noms = s.tontines().membres(t.id(), moi.id()).stream()
                .collect(Collectors.toMap(Membre::id, Membre::nom));
        String lignes = chaque(toutes, o -> "<tr><td>" + o.id() + "</td><td>" + date(o.date()) + "</td><td>"
                + e(noms.get(o.membreId())) + "</td><td>" + e(o.type().libelle()) + "</td><td>" + o.periode()
                + "</td><td>" + e(fcfa(o.montant())) + "</td><td>" + e(noms.get(o.auteurId())) + "</td><td>"
                + e(o.motif()) + si(o.reference() != null, " · réf. " + e(o.reference()))
                + " " + recuDe(t, moi, o.membreId(), o.id()) + si(valides.contains(o.id()), "<details><summary>Corriger</summary>"
                + g.formulaire(ctx, "/t/" + t.id() + "/corrections", "colonne", cache("operation", o.id())
                + "<input name=\"motif\" placeholder=\"Motif\" maxlength=\"200\" required>"
                + bouton("Annuler l'opération", "danger")) + "</details>") + "</td></tr>");
        g.pageTontine(ctx, t, moi, "operations",
                "<p>Aucune opération n'est supprimée : une erreur se corrige par une écriture inverse.</p>"
                        + tableau("N°|Date|Membre|Nature|Période|Montant|Auteur|Détail", lignes));
    }

    Membre moi(Echange ctx) {
        String telephone = telephoneConnecte(ctx);
        long tontineId = id(ctx);
        return s.tontines().adhesions(telephone).stream()
                .filter(m -> m.tontineId() == tontineId)
                .findFirst()
                .orElseThrow(() -> new AccesRefuse("F4", "Vous n'êtes pas membre de cette tontine."));
    }

    static long id(Echange ctx) {
        return nombre(ctx.pathParam("id"));
    }

    static String page(Echange ctx, String onglet) {
        return "/t/" + id(ctx) + "/" + onglet;
    }

    private static Sexe sexe(Echange ctx) {
        return Arrays.stream(Sexe.values()).filter(x -> x.name().equals(texte(ctx, "sexe"))).findFirst()
                .orElseThrow(() -> new RegleViolee("F1", "Précisez le sexe : homme ou femme."));
    }

    private static Role role(Echange ctx) {
        return Arrays.stream(Role.values()).filter(r -> r.name().equals(texte(ctx, "role"))).findFirst()
                .orElse(Role.MEMBRE);
    }
}
