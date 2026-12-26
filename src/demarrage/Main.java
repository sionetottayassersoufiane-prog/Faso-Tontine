package demarrage;

import entree.ApiRest;
import entree.MenuUssd;
import entree.PagesWeb;
import entree.Serveur;
import org.postgresql.ds.PGSimpleDataSource;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setUrl(env("FASOTONTINE_DB_URL", "jdbc:postgresql://localhost:5432/fasotontine"));
        source.setUser(env("FASOTONTINE_DB_USER", "fasotontine"));
        source.setPassword(env("FASOTONTINE_DB_PASSWORD", "fasotontine"));
        Services services = Composition.construire(source,
                Path.of(env("FASOTONTINE_JOURNAL", "notifications.log")));
        MenuUssd ussd = new MenuUssd(services.auth(), services.tontines(), services.tours(),
                services.cotisations(), services.horloge(), services.recus());
        if (args.length > 0 && args[0].equals("ussd")) {
            console(ussd);
            System.exit(0);
        }
        demarrer(services, ussd, Integer.parseInt(env("PORT", "7070")));
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
            try {
                services.notifications().programmerEcheances();
                services.notifications().traiterFile();
            } catch (RuntimeException e) {
                System.err.println("Notifications en échec : " + e.getMessage());
            }
        }, 2, 10, TimeUnit.SECONDS);
    }

    public static Serveur demarrer(Services services, MenuUssd ussd, int port) {
        ApiRest api = new ApiRest(services, ussd);
        PagesWeb pages = new PagesWeb(services, ussd);
        Serveur serveur = new Serveur((echange, erreur) -> {
            if (echange.chemin().startsWith("/api/")) {
                api.erreur(echange, erreur);
            } else {
                pages.erreur(echange, erreur);
            }
        });
        api.installer(serveur);
        pages.installer(serveur);
        serveur.demarrer(port);
        return serveur;
    }

    private static void console(MenuUssd ussd) {
        Scanner clavier = new Scanner(System.in, "UTF-8");
        System.out.print("Numéro de téléphone : ");
        String telephone = clavier.nextLine().trim();
        System.out.println("Composez " + MenuUssd.CODE);
        String session = UUID.randomUUID().toString();
        while (clavier.hasNextLine()) {
            MenuUssd.Reponse r = ussd.traiter(session, telephone, clavier.nextLine());
            System.out.println("\n" + r.texte() + "\n");
            if (r.fin()) {
                return;
            }
        }
    }

    private static String env(String nom, String defaut) {
        String valeur = System.getenv(nom);
        return valeur == null || valeur.isBlank() ? defaut : valeur;
    }
}
