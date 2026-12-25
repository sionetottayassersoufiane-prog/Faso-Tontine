package tests;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import entree.Serveur;
import entree.MenuUssd;
import demarrage.*;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Statement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

class PagesWebIT {
    private static Serveur serveur;
    private static String racine;

    @BeforeAll
    static void demarrer() throws Exception {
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
        JeuSongTaaba.charger(services);
        MenuUssd ussd = new MenuUssd(services.auth(), services.tontines(), services.tours(),
                services.cotisations(), services.horloge(), services.recus());
        serveur = Main.demarrer(services, ussd, 0);
        racine = "http://localhost:" + serveur.port();
    }

    @AfterAll
    static void arreter() {
        if (serveur != null) {
            serveur.arreter();
        }
    }

    @Test
    void unVisiteurEstRenvoyeVersLaConnexion() throws Exception {
        HttpResponse<String> reponse = lire(client(), "/t/1/cotisations");
        assertTrue(reponse.uri().getPath().equals("/connexion"));
        assertFalse(reponse.body().contains("Ouédraogo"));
    }

    @Test
    void unFormulaireSansJetonEstRefuse() throws Exception {
        HttpClient client = connecte("70000001");
        assertEquals(403, envoyer(client, "/t/1/tirage", "csrf=faux").statusCode());
    }

    @Test
    void unMembreNAccedeNiAuJournalNiAuxBoutonsDuBureau() throws Exception {
        HttpClient client = connecte("70000005");
        String cotisations = lire(client, "/t/1/cotisations").body();
        assertFalse(cotisations.contains("Encaisser"));
        assertFalse(cotisations.contains("70000001"), cotisations);
        HttpResponse<String> journal = lire(client, "/t/1/operations");
        assertTrue(journal.body().contains("réservée"));
        String jeton = jeton(cotisations);
        String refus = envoyer(client, "/t/1/cotisations",
                "csrf=" + jeton + "&membre=1&periode=1&retour=/t/1/cotisations").body();
        assertTrue(refus.contains("réservée"));
    }

    @Test
    void lesSaisiesSontEchappees() throws Exception {
        HttpClient client = connecte("70000001");
        String jeton = jeton(lire(client, "/").body());
        String corps = "csrf=" + jeton + "&nomPresidente=Awa&sexe=FEMME&montant=1000&periodicite=MENSUELLE&maxMembres=5"
                + "&dateDebut=2099-01-01&nom=" + URLEncoder.encode("<script>x</script>", StandardCharsets.UTF_8);
        String page = envoyer(client, "/tontines", corps).body();
        assertTrue(page.contains("&lt;script&gt;"));
        assertFalse(page.contains("<script>"));
    }

    @Test
    void unRecuSeTelechargeEtSeVerifieParImage() throws Exception {
        assumeTrue(PagesWebIT.class.getResource("/polices/DejaVuSans.ttf") != null
                        && PagesWebIT.class.getResource("/polices/DejaVuSans-Bold.ttf") != null,
                "Recette PDF/QR Web bloquée : les polices DejaVu attendues par PdfRecu sont absentes du dépôt.");
        HttpClient presidence = connecte("70000001");
        String jeton = jeton(lire(presidence, "/t/1/cotisations").body());
        String page = envoyer(presidence, "/t/1/cotisations",
                "csrf=" + jeton + "&membre=5&periode=1&mode=ESPECES&retour=/t/1/cotisations").body();
        Matcher lien = Pattern.compile("/t/1/recus/([0-9]+)").matcher(page);
        assertTrue(lien.find(), "Lien vers le reçu absent");
        HttpResponse<byte[]> pdf = presidence.send(HttpRequest.newBuilder(URI.create(racine + lien.group() + "/pdf"))
                .build(), HttpResponse.BodyHandlers.ofByteArray());
        assertEquals("application/pdf", pdf.headers().firstValue("Content-Type").orElseThrow());
        byte[] image;
        try (PDDocument document = PDDocument.load(pdf.body());
             ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            ImageIO.write(new PDFRenderer(document).renderImageWithDPI(0, 150), "png", sortie);
            image = sortie.toByteArray();
        }
        assertTrue(televerser(presidence, jeton, image).contains("Paiement confirmé"));
        assertTrue(televerser(presidence, jeton, new byte[]{1, 2, 3}).contains("Aucun QR code lisible"));
        assertEquals("Formulaire expiré. Rechargez la page.", televerser(presidence, "faux", image));
        String refus = lire(connecte("70000002"), "/t/1/verification").body();
        assertTrue(refus.contains("réservée"));
        assertTrue(lire(connecte("70000003"), lien.group() + "/pdf").body().contains("accessible"));
    }

    private static String televerser(HttpClient client, String jeton, byte[] image) throws Exception {
        ByteArrayOutputStream corps = new ByteArrayOutputStream();
        corps.write(("--x1\r\nContent-Disposition: form-data; name=\"csrf\"\r\n\r\n" + jeton
                + "\r\n--x1\r\nContent-Disposition: form-data; name=\"image\"; filename=\"qr.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        corps.write(image);
        corps.write("\r\n--x1--\r\n".getBytes(StandardCharsets.UTF_8));
        return client.send(HttpRequest.newBuilder(URI.create(racine + "/t/1/verification"))
                        .header("Content-Type", "multipart/form-data; boundary=x1")
                        .POST(HttpRequest.BodyPublishers.ofByteArray(corps.toByteArray())).build(),
                HttpResponse.BodyHandlers.ofString()).body();
    }

    private static HttpClient client() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    private static HttpClient connecte(String telephone) throws Exception {
        HttpClient client = client();
        String jeton = jeton(lire(client, "/connexion").body());
        String accueil = envoyer(client, "/connexion",
                "csrf=" + jeton + "&telephone=" + telephone + "&pin=" + JeuSongTaaba.PIN).body();
        assertTrue(accueil.contains("Mes tontines"));
        return client;
    }

    private static String jeton(String page) {
        Matcher m = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(page);
        assertTrue(m.find(), "Jeton absent");
        return m.group(1);
    }

    private static HttpResponse<String> lire(HttpClient client, String chemin) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(racine + chemin)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> envoyer(HttpClient client, String chemin, String corps) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(racine + chemin))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(corps)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
