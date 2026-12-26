package entree;

import demarrage.Services;
import domaine.modele.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ApiRest {
    record Connexion(String telephone, String pin) {
    }

    record NouvelleTontine(String nomPresidente, Sexe sexePresidente, String nom, long montant, Periodicite periodicite, int maxMembres,
                           String dateDebut) {
    }

    record FicheMembre(String nom, String telephone, Sexe sexe, Role role, String pin) {
    }

    record Ordre(List<Long> membres) {
    }

    record Cotisation(long membreId, int periode, String mode, String reference) {
    }

    record Correction(long operationId, String motif) {
    }

    record Saisie(String session, String telephone, String saisie) {
    }

    record CodeRecu(String code) {
    }

    private record Jeton(String telephone, Instant expiration) {
    }

    private final Services s;
    private final MenuUssd ussd;
    private final Map<String, Jeton> jetons = new ConcurrentHashMap<>();
    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new SimpleModule()
                    .addSerializer(LocalDate.class, ToStringSerializer.instance)
                    .addSerializer(LocalDateTime.class, ToStringSerializer.instance));

    public ApiRest(Services s, MenuUssd ussd) {
        this.s = s;
        this.ussd = ussd;
    }

    public void installer(Serveur app) {
        app.post("/api/connexion", ctx -> {
            Connexion c = corps(ctx, Connexion.class);
            String telephone = s.auth().connecter(c.telephone(), c.pin());
            Instant maintenant = Instant.now();
            jetons.entrySet().removeIf(entree -> !entree.getValue().expiration().isAfter(maintenant));
            String jeton = UUID.randomUUID().toString();
            jetons.put(jeton, new Jeton(telephone, maintenant.plus(Duration.ofHours(8))));
            repondre(ctx, Map.of("jeton", jeton));
        });
        app.post("/api/ussd", ctx -> {
            Saisie x = corps(ctx, Saisie.class);
            if (x.session() == null || x.telephone() == null) {
                throw new RegleViolee("F10", "Session et téléphone obligatoires.");
            }
            repondre(ctx, ussd.traiter(x.session(), x.telephone(), x.saisie()));
        });
        app.get("/api/tontines", ctx -> repondre(ctx, s.tontines().adhesions(telephone(ctx))));
        app.post("/api/tontines", ctx -> {
            String telephone = telephone(ctx);
            NouvelleTontine n = corps(ctx, NouvelleTontine.class);
            if (n.dateDebut() == null || !n.dateDebut().matches("\\d{4}-\\d{2}-\\d{2}")) {
                throw new RegleViolee("F1", "Date de début attendue au format AAAA-MM-JJ.");
            }
            repondre(ctx.status(201), s.tontines().creer(telephone, n.nomPresidente(), n.sexePresidente(),
                    n.nom(), n.montant(),
                    n.periodicite(), n.maxMembres(), LocalDate.parse(n.dateDebut())));
        });
        app.get("/api/tontines/{id}/membres",
                ctx -> repondre(ctx, s.tontines().membres(tontine(ctx), acteur(ctx))));
        app.post("/api/tontines/{id}/membres", ctx -> {
            FicheMembre f = corps(ctx, FicheMembre.class);
            repondre(ctx.status(201), s.tontines().inscrire(tontine(ctx), acteur(ctx), f.nom(), f.telephone(),
                    f.sexe(), f.role() == null ? Role.MEMBRE : f.role(), f.pin()));
        });
        app.put("/api/tontines/{id}/membres/{membre}", ctx -> {
            FicheMembre f = corps(ctx, FicheMembre.class);
            s.tontines().modifier(tontine(ctx), acteur(ctx), nombre(ctx, "membre"), f.nom(), f.telephone(), f.sexe(),
                    f.role() == null ? Role.MEMBRE : f.role());
            ctx.status(204);
        });
        app.delete("/api/tontines/{id}/membres/{membre}", ctx -> {
            s.tontines().desactiver(tontine(ctx), acteur(ctx), nombre(ctx, "membre"));
            ctx.status(204);
        });
        app.post("/api/tontines/{id}/tirage", ctx -> {
            s.tours().tirerAuSort(tontine(ctx), acteur(ctx));
            ctx.status(204);
        });
        app.post("/api/tontines/{id}/ordre", ctx -> {
            Ordre ordre = corps(ctx, Ordre.class);
            s.tours().ordonner(tontine(ctx), acteur(ctx), ordre.membres() == null ? List.of() : ordre.membres());
            ctx.status(204);
        });
        app.get("/api/tontines/{id}/calendrier",
                ctx -> repondre(ctx, s.tours().calendrier(tontine(ctx), acteur(ctx))));
        app.get("/api/tontines/{id}/periodes/{periode}", ctx ->
                repondre(ctx, s.cotisations().etat(tontine(ctx), acteur(ctx), (int) nombre(ctx, "periode"))));
        app.post("/api/tontines/{id}/cotisations", ctx -> {
            Cotisation c = corps(ctx, Cotisation.class);
            repondre(ctx.status(201),
                    s.cotisations().enregistrer(tontine(ctx), acteur(ctx), c.membreId(), c.periode(),
                            c.mode(), c.reference()));
        });
        app.post("/api/tontines/{id}/penalites", ctx -> {
            Cotisation c = corps(ctx, Cotisation.class);
            s.cotisations().reglerPenalite(tontine(ctx), acteur(ctx), c.membreId(), c.periode());
            ctx.status(204);
        });
        app.post("/api/tontines/{id}/versements/{periode}", ctx -> repondre(ctx.status(201),
                s.tours().verser(tontine(ctx), acteur(ctx), (int) nombre(ctx, "periode"))));
        app.post("/api/tontines/{id}/corrections", ctx -> {
            Correction c = corps(ctx, Correction.class);
            s.cotisations().corriger(tontine(ctx), acteur(ctx), c.operationId(), c.motif());
            ctx.status(204);
        });
        app.get("/api/tontines/{id}/operations",
                ctx -> repondre(ctx, s.cotisations().journal(tontine(ctx), acteur(ctx))));
        app.get("/api/tontines/{id}/recus", ctx -> repondre(ctx,
                s.recus().mesRecus(tontine(ctx), acteur(ctx)).stream().map(ApiRest::resume).toList()));
        app.post("/api/tontines/{id}/verification", ctx -> {
            CodeRecu c = corps(ctx, CodeRecu.class);
            repondre(ctx, s.recus().verifier(tontine(ctx), acteur(ctx), c.code())
                    .map(ApiRest::resume)
                    .orElseGet(() -> Map.of("etat", "Introuvable")));
        });
        app.post("/api/tontines/{id}/relances/{periode}", ctx -> repondre(ctx, Map.of("relances",
                s.notifications().relancer(tontine(ctx), acteur(ctx), (int) nombre(ctx, "periode")))));
        app.post("/api/tontines/{id}/messages/{message}/renvoi", ctx -> {
            s.notifications().renvoyer(tontine(ctx), acteur(ctx), nombre(ctx, "message"));
            ctx.status(204);
        });
        app.get("/api/tontines/{id}/solde",
                ctx -> repondre(ctx, s.cotisations().solde(tontine(ctx), acteur(ctx))));
    }

    private static Map<String, Object> resume(RecuConsulte c) {
        Recu r = c.recu();
        return Map.of("etat", c.etat(), "numero", r.numero(), "code", r.code(), "membre", r.membre(),
                "montant", r.montant(), "periode", r.periode());
    }

    private String telephone(Echange ctx) {
        String entete = ctx.header("Authorization");
        Jeton jeton = entete != null && entete.startsWith("Bearer ") ? jetons.get(entete.substring(7)) : null;
        if (jeton != null && !jeton.expiration().isAfter(Instant.now())) {
            jetons.remove(entete.substring(7), jeton);
            jeton = null;
        }
        if (jeton == null) {
            throw new AccesRefuse("RG11", "Connectez-vous d'abord.");
        }
        return jeton.telephone();
    }

    private long acteur(Echange ctx) {
        long tontineId = tontine(ctx);
        return s.tontines().adhesions(telephone(ctx)).stream()
                .filter(m -> m.tontineId() == tontineId)
                .map(Membre::id)
                .findFirst()
                .orElseThrow(() -> new AccesRefuse("F4", "Vous n'êtes pas membre de cette tontine."));
    }

    private static long tontine(Echange ctx) {
        return nombre(ctx, "id");
    }

    private static long nombre(Echange ctx, String nom) {
        try {
            return Long.parseLong(ctx.pathParam(nom));
        } catch (NumberFormatException e) {
            throw new RegleViolee("F1", "Identifiant invalide.");
        }
    }

    private <T> T corps(Echange ctx, Class<T> type) {
        try {
            return json.readValue(ctx.body(), type);
        } catch (java.io.IOException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RegleViolee regle) {
                throw regle;
            }
            throw new RegleViolee("F1", "Requête JSON invalide.");
        }
    }

    private void repondre(Echange ctx, Object valeur) {
        try {
            ctx.corpsReponse("application/json; charset=utf-8", json.writeValueAsString(valeur));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public void erreur(Echange ctx, RegleViolee e) {
        int statut = !(e instanceof AccesRefuse) ? 422 : e.regle().equals("RG11") ? 401 : 403;
        ctx.status(statut);
        repondre(ctx, Map.of("regle", e.regle(), "message", e.getMessage()));
    }
}
