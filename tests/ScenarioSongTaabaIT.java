package tests;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import entree.Serveur;
import entree.MenuUssd;
import demarrage.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

class ScenarioSongTaabaIT {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private String racine;

    @Test
    void scenarioCommunDeBoutEnBout() throws Exception {
        String url = System.getenv("FASOTONTINE_TEST_DB_URL");
        assumeTrue(url != null, "Base de test non configurée");
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setUrl(url);
        source.setUser(System.getenv("FASOTONTINE_TEST_DB_USER"));
        source.setPassword(System.getenv("FASOTONTINE_TEST_DB_PASSWORD"));
        try (Connection c = source.getConnection(); Statement s = c.createStatement()) {
            s.execute("DROP TABLE IF EXISTS verifications_recus, recus, messages, traces_ordre, tours, operations, comptes, membres, tontines CASCADE");
        }
        Services services = Composition.construire(source, Files.createTempFile("notif", ".log"));
        MenuUssd ussd = new MenuUssd(services.auth(), services.tontines(), services.tours(),
                services.cotisations(), services.horloge(), services.recus());
        Serveur serveur = Main.demarrer(services, ussd, 0);
        racine = "http://localhost:" + serveur.port();
        try {
            derouler(services);
            try (Connection c = source.getConnection(); Statement s = c.createStatement()) {
                assertThrows(SQLException.class, () -> s.execute("UPDATE operations SET montant = 1"));
                assertThrows(SQLException.class, () -> s.execute("DELETE FROM operations"));
            }
        } finally {
            serveur.arreter();
        }
    }

    private void derouler(Services services) throws Exception {
        services.auth().creerCompte("70000001", "1234");
        String awa = connecter("70000001");
        LocalDate debut = services.horloge().maintenant().toLocalDate().plusDays(5);
        long id = appel(201, "POST", "/api/tontines", awa, """
                {"nomPresidente":"Awa Ouédraogo","sexePresidente":"FEMME","nom":"Song-Taaba","montant":5000,
                 "periodicite":"HEBDOMADAIRE","maxMembres":12,"dateDebut":"%s"}""".formatted(debut))
                .get("id").asLong();
        String base = "/api/tontines/" + id;
        for (int n = 2; n <= 12; n++) {
            String telephone = (n < 10 ? "700000" : "760000") + String.format("%02d", n);
            appel(201, "POST", base + "/membres", awa, """
                    {"nom":"Membre %d","telephone":"%s","sexe":"FEMME","role":"%s","pin":"1234"}"""
                    .formatted(n, telephone, n == 2 ? "TRESORIER" : "MEMBRE"));
        }
        assertEquals("RG04", appel(422, "POST", base + "/membres", awa,
                "{\"nom\":\"Treize\",\"telephone\":\"70000013\",\"sexe\":\"HOMME\",\"pin\":\"1234\"}").get("regle").asText());
        appel(204, "POST", base + "/tirage", awa, "");
        assertEquals(12, appel(200, "GET", base + "/calendrier", awa, null).size());
        JsonNode membres = appel(200, "GET", base + "/membres", awa, null);
        for (JsonNode membre : membres) {
            appel(201, "POST", base + "/cotisations", awa, cotisation(membre, 1));
        }
        assertEquals(60000, appel(201, "POST", base + "/versements/1", awa, "").get("montant").asLong());
        services.horloge().regler(debut.plusWeeks(1).plusDays(3).atTime(13, 0));
        awa = connecter("70000001");
        appel(201, "POST", base + "/cotisations", awa, cotisation(membres.get(4), 2));
        String salif = connecter("70000005");
        assertEquals(500, appel(200, "GET", base + "/solde", salif, null).get("penalitesDues").asLong());
        assertEquals("RG05", appel(422, "POST", base + "/cotisations", awa, cotisation(membres.get(4), 2))
                .get("regle").asText());
        assertEquals("RG08", appel(422, "POST", base + "/versements/3", awa, "").get("regle").asText());
        assertEquals("RG09", appel(403, "POST", base + "/versements/2", salif, "").get("regle").asText());
        long operation = appel(200, "GET", base + "/operations", awa, null).get(12 + 1).get("id").asLong();
        appel(204, "POST", base + "/corrections", awa,
                "{\"operationId\":%d,\"motif\":\"Saisie erronée\"}".formatted(operation));
        String code = appel(200, "GET", base + "/recus", salif, null).get(0).get("code").asText();
        assertEquals("Annulé / corrigé", appel(200, "POST", base + "/verification", awa,
                "{\"code\":\"%s\"}".formatted(code)).get("etat").asText());
        assertEquals("RG09", appel(403, "POST", base + "/verification", salif,
                "{\"code\":\"%s\"}".formatted(code)).get("regle").asText());
        assertTrue(appel(200, "POST", base + "/relances/3", awa, "").get("relances").asInt() > 0);
        assertTrue(services.notifications().traiterFile() > 0);
        appel(200, "POST", "/api/ussd", null,
                "{\"session\":\"a\",\"telephone\":\"70000003\",\"saisie\":\"*144*88#\"}");
    }

    private static String cotisation(JsonNode membre, int periode) {
        return "{\"membreId\":%d,\"periode\":%d}".formatted(membre.get("id").asLong(), periode);
    }

    private String connecter(String telephone) throws Exception {
        return appel(200, "POST", "/api/connexion", null,
                "{\"telephone\":\"%s\",\"pin\":\"1234\"}".formatted(telephone)).get("jeton").asText();
    }

    private JsonNode appel(int attendu, String methode, String chemin, String jeton, String corps) throws Exception {
        HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(racine + chemin))
                .method(methode, corps == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corps));
        if (jeton != null) {
            requete.header("Authorization", "Bearer " + jeton);
        }
        HttpResponse<String> reponse = client.send(requete.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(attendu, reponse.statusCode(), chemin + " " + reponse.body());
        return reponse.body().isBlank() ? null : json.readTree(reponse.body());
    }
}
