package entree;

import domaine.modele.RegleViolee;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class Serveur {
    private record Route(String methode, String[] segments, Consumer<Echange> action) {
    }

    private final List<Route> routes = new ArrayList<>();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final BiConsumer<Echange, RegleViolee> gestionErreur;
    private Consumer<Echange> filtre = echange -> {
    };
    private HttpServer http;
    private ExecutorService executeur;

    public Serveur(BiConsumer<Echange, RegleViolee> gestionErreur) {
        this.gestionErreur = gestionErreur;
    }

    public static final class Interruption extends RuntimeException {
    }

    public void avant(Consumer<Echange> action) {
        filtre = action;
    }

    public void get(String chemin, Consumer<Echange> action) {
        ajouter("GET", chemin, action);
    }

    public void post(String chemin, Consumer<Echange> action) {
        ajouter("POST", chemin, action);
    }

    public void put(String chemin, Consumer<Echange> action) {
        ajouter("PUT", chemin, action);
    }

    public void delete(String chemin, Consumer<Echange> action) {
        ajouter("DELETE", chemin, action);
    }

    public void demarrer(int port) {
        try {
            http = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException e) {
            throw new UncheckedIOException("Port " + port + " indisponible", e);
        }
        executeur = Executors.newFixedThreadPool(16);
        http.setExecutor(executeur);
        http.createContext("/", this::traiter);
        http.start();
        System.out.println("FasoTontine disponible sur http://localhost:" + port());
    }

    public int port() {
        return http.getAddress().getPort();
    }

    public void arreter() {
        http.stop(0);
        executeur.shutdown();
    }

    private void ajouter(String methode, String chemin, Consumer<Echange> action) {
        routes.add(new Route(methode, chemin.split("/"), action));
    }

    private void traiter(HttpExchange requete) throws IOException {
        sessions.values().removeIf(s -> s.vue().isBefore(Instant.now().minus(Duration.ofHours(8))));
        try (requete) {
            Echange echange = new Echange(requete, sessions);
            try {
                router(echange);
            } catch (Interruption arret) {
                echange.status(403).corpsReponse("text/plain; charset=utf-8", "Formulaire expiré. Rechargez la page.");
            } catch (RegleViolee e) {
                gestionErreur.accept(echange, e);
            } catch (RuntimeException e) {
                e.printStackTrace();
                echange.status(500).corpsReponse("text/plain; charset=utf-8", "Erreur interne. Réessayez.");
            }
            echange.envoyer();
        }
    }

    private void router(Echange echange) {
        String[] segments = echange.chemin().split("/");
        for (Route route : routes) {
            if (route.methode().equals(echange.methode()) && correspond(route.segments(), segments, echange)) {
                filtre.accept(echange);
                route.action().accept(echange);
                return;
            }
        }
        echange.status(404).corpsReponse("text/plain; charset=utf-8", "Page introuvable.");
    }

    private static boolean correspond(String[] modele, String[] reel, Echange echange) {
        if (modele.length != reel.length) {
            return false;
        }
        for (int i = 0; i < modele.length; i++) {
            boolean variable = modele[i].startsWith("{");
            if (!variable && !modele[i].equals(reel[i])) {
                return false;
            }
        }
        for (int i = 0; i < modele.length; i++) {
            if (modele[i].startsWith("{")) {
                echange.parametre(modele[i].substring(1, modele[i].length() - 1), reel[i]);
            }
        }
        return true;
    }
}
