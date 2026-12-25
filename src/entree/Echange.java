package entree;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Echange {
    private static final int TAILLE_MAX = 64 * 1024;
    private static final int ENVOI_MAX = 12 * 1024 * 1024;
    private static final long REJET_MAX = 40L * 1024 * 1024;

    private final HttpExchange http;
    private final Map<String, Session> sessions;
    private static final Pattern NOM_PARTIE = Pattern.compile("[; ]name=\"([^\"]*)\"");

    private final Map<String, String> chemins = new HashMap<>();
    private final String corps;
    private final Map<String, String> formulaire;
    private final Map<String, byte[]> fichiers = new HashMap<>();
    private boolean tropGros;
    private String sessionId;
    private Session session;
    private int statut = 200;
    private String type = "text/plain; charset=utf-8";
    private byte[] reponse = new byte[0];

    Echange(HttpExchange http, Map<String, Session> sessions) throws IOException {
        this.http = http;
        this.sessions = sessions;
        String cookies = http.getRequestHeaders().getFirst("Cookie");
        if (cookies != null) {
            for (String morceau : cookies.split(";")) {
                String[] paire = morceau.trim().split("=", 2);
                if (paire.length == 2 && paire[0].equals("sid") && sessions.containsKey(paire[1])) {
                    sessionId = paire[1];
                    session = sessions.get(sessionId);
                    session.toucher();
                }
            }
        }
        String contenu = http.getRequestHeaders().getFirst("Content-Type");
        boolean envoi = contenu != null && contenu.startsWith("multipart/form-data") && session != null
                && session.lire("telephone") != null
                && http.getRequestURI().getPath().matches("/t/[0-9]+/verification");
        byte[] octets = http.getRequestBody().readNBytes(envoi ? ENVOI_MAX + 1 : TAILLE_MAX);
        if (envoi && octets.length > ENVOI_MAX) {
            tropGros = true;
            ignorerLeReste(http.getRequestBody());
        }
        this.corps = envoi ? "" : new String(octets, StandardCharsets.UTF_8);
        if (envoi) {
            this.formulaire = lireParties(octets, contenu);
        } else {
            this.formulaire = contenu != null && contenu.startsWith("application/x-www-form-urlencoded")
                    ? decoder(corps) : Map.of();
        }
    }

    public byte[] fichier(String nom) {
        return fichiers.get(nom);
    }

    public boolean envoiTropGros() {
        return tropGros;
    }

    private static void ignorerLeReste(InputStream flux) throws IOException {
        byte[] tampon = new byte[65536];
        long ignores = 0;
        int lus = flux.read(tampon);
        while (lus >= 0 && ignores < REJET_MAX) {
            ignores += lus;
            lus = flux.read(tampon);
        }
    }

    private Map<String, String> lireParties(byte[] octets, String contenu) {
        Map<String, String> champs = new HashMap<>();
        int position = contenu.indexOf("boundary=");
        if (position < 0) {
            return champs;
        }
        String limite = "--" + contenu.substring(position + 9).replace("\"", "").split(";")[0].trim();
        for (String partie : new String(octets, StandardCharsets.ISO_8859_1).split(Pattern.quote(limite))) {
            int separation = partie.indexOf("\r\n\r\n");
            if (separation < 0) {
                continue;
            }
            String entetes = partie.substring(0, separation);
            Matcher nom = NOM_PARTIE.matcher(entetes);
            if (!nom.find()) {
                continue;
            }
            String valeur = partie.substring(separation + 4, Math.max(separation + 4, partie.length() - 2));
            byte[] brut = valeur.getBytes(StandardCharsets.ISO_8859_1);
            if (entetes.contains("filename=")) {
                if (brut.length > 0 && !tropGros) {
                    fichiers.put(nom.group(1), brut);
                }
            } else {
                champs.put(nom.group(1), new String(brut, StandardCharsets.UTF_8));
            }
        }
        return champs;
    }

    public String methode() {
        return http.getRequestMethod();
    }

    public String chemin() {
        return http.getRequestURI().getPath();
    }

    public String adresseCourante() {
        String requete = http.getRequestURI().getRawQuery();
        return requete == null ? chemin() : chemin() + "?" + requete;
    }

    public String pathParam(String nom) {
        return chemins.get(nom);
    }

    void parametre(String nom, String valeur) {
        chemins.put(nom, valeur);
    }

    public String queryParam(String nom) {
        String requete = http.getRequestURI().getRawQuery();
        return requete == null ? null : decoder(requete).get(nom);
    }

    public String formParam(String nom) {
        return formulaire.get(nom);
    }

    public String header(String nom) {
        return http.getRequestHeaders().getFirst(nom);
    }

    public String body() {
        return corps;
    }

    public Session session() {
        if (session == null) {
            ouvrir(new Session());
        }
        return session;
    }

    public void renouvelerSession() {
        Session courante = session();
        sessions.remove(sessionId);
        ouvrir(courante);
    }

    public void fermerSession() {
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
        session = null;
        http.getResponseHeaders().add("Set-Cookie", "sid=; Path=/; Max-Age=0; HttpOnly; SameSite=Strict");
    }

    public Echange status(int code) {
        statut = code;
        return this;
    }

    public void corpsReponse(String typeContenu, String texte) {
        type = typeContenu;
        reponse = texte.getBytes(StandardCharsets.UTF_8);
    }

    public void html(String page) {
        corpsReponse("text/html; charset=utf-8", page);
    }

    public void fichierJoint(String typeContenu, String nom, byte[] contenu) {
        type = typeContenu;
        reponse = contenu;
        http.getResponseHeaders().set("Content-Disposition",
                "attachment; filename=\"" + nom.replaceAll("[^A-Za-z0-9._-]", "_") + "\"");
        http.getResponseHeaders().set("Cache-Control", "no-store");
    }

    public void image(String typeContenu, byte[] contenu) {
        type = typeContenu;
        reponse = contenu;
    }

    public void redirect(String destination) {
        statut = 303;
        http.getResponseHeaders().set("Location", destination);
    }

    void envoyer() throws IOException {
        http.getResponseHeaders().set("Content-Type", type);
        http.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        http.getResponseHeaders().set("X-Frame-Options", "DENY");
        boolean sansCorps = statut == 204 || statut == 303;
        http.sendResponseHeaders(statut, sansCorps || reponse.length == 0 ? -1 : reponse.length);
        if (!sansCorps && reponse.length > 0) {
            try (OutputStream flux = http.getResponseBody()) {
                flux.write(reponse);
            }
        }
    }

    private void ouvrir(Session nouvelle) {
        sessionId = UUID.randomUUID().toString();
        session = nouvelle;
        sessions.put(sessionId, nouvelle);
        http.getResponseHeaders().add("Set-Cookie", "sid=" + sessionId + "; Path=/; HttpOnly; SameSite=Strict");
    }

    private static Map<String, String> decoder(String texte) {
        Map<String, String> resultat = new HashMap<>();
        for (String paire : texte.split("&")) {
            String[] parts = paire.split("=", 2);
            try {
                resultat.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        parts.length == 2 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
            } catch (IllegalArgumentException ignoree) {
                resultat.remove(parts[0]);
            }
        }
        return resultat;
    }
}
