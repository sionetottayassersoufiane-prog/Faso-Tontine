import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Mesure les délais Kanban à partir des dates réellement saisies dans un CSV.
 * Format : carte;responsable;a_faire;analyse;en_cours;revue;test;termine
 */
public final class FluxKanban {
    private static final String[] COLONNES = {
        "À faire", "Analyse", "En cours", "Revue", "Test", "Terminé"
    };
    private static final String[] COULEURS = {
        "#d9d9d9", "#c9b6e4", "#f4c95d", "#7fb3d5", "#f19c79", "#0ea5e9"
    };

    private FluxKanban() { }

    private record Carte(String nom, String responsable, LocalDate[] dates) {
        int colonneAu(LocalDate jour) {
            int resultat = -1;
            for (int i = 0; i < dates.length; i++) {
                if (dates[i] != null && !dates[i].isAfter(jour)) {
                    resultat = i;
                }
            }
            return resultat;
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            System.err.println("Usage : java docs/FluxKanban.java [docs/cartes.csv]");
            System.exit(2);
        }

        Path fichier = Path.of(args.length == 1 ? args[0] : "docs/cartes.csv");
        List<Carte> cartes = lireCartes(fichier);

        mesurer(cartes, "Lead time", 0);
        mesurer(cartes, "Cycle time", 2);

        List<LocalDate> dates = cartes.stream()
            .flatMap(c -> java.util.Arrays.stream(c.dates()))
            .filter(d -> d != null)
            .sorted()
            .toList();

        if (dates.isEmpty()) {
            System.out.println("Aucune date saisie : le diagramme sera créé dès qu'une date réelle sera renseignée.");
            return;
        }

        Path sortie = fichier.resolveSibling("flux-cumule.svg");
        Files.writeString(sortie,
            diagramme(cartes, dates.get(0), dates.get(dates.size() - 1)),
            StandardCharsets.UTF_8);
        System.out.println("Diagramme écrit : " + sortie);
    }

    private static List<Carte> lireCartes(Path fichier) throws IOException {
        List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Le fichier CSV est vide.");
        }

        String entete = lignes.get(0).replace("\uFEFF", "").trim();
        String attendu = "carte;responsable;a_faire;analyse;en_cours;revue;test;termine";
        if (!entete.equalsIgnoreCase(attendu)) {
            throw new IllegalArgumentException("En-tête CSV incorrect. En-tête attendu : " + attendu);
        }

        List<Carte> cartes = new ArrayList<>();
        for (int numero = 2; numero <= lignes.size(); numero++) {
            String ligne = lignes.get(numero - 1);
            if (ligne.isBlank()) continue;

            String[] champs = ligne.split(";", -1);
            if (champs.length != 8) {
                throw new IllegalArgumentException("Ligne " + numero + " : 8 colonnes attendues.");
            }
            String nom = champs[0].trim();
            String responsable = champs[1].trim();
            if (nom.isEmpty() || responsable.isEmpty()) {
                throw new IllegalArgumentException("Ligne " + numero + " : carte et responsable obligatoires.");
            }

            LocalDate[] dates = new LocalDate[COLONNES.length];
            LocalDate precedente = null;
            boolean trou = false;
            for (int i = 0; i < dates.length; i++) {
                String valeur = champs[i + 2].trim();
                if (valeur.isEmpty()) {
                    trou = true;
                    continue;
                }
                if (trou) {
                    throw new IllegalArgumentException("Ligne " + numero
                        + " : une date d'étape précédente manque avant " + COLONNES[i] + ".");
                }
                try {
                    dates[i] = LocalDate.parse(valeur);
                } catch (RuntimeException e) {
                    throw new IllegalArgumentException("Ligne " + numero
                        + " : date invalide pour " + COLONNES[i] + " (format AAAA-MM-JJ).", e);
                }
                if (precedente != null && dates[i].isBefore(precedente)) {
                    throw new IllegalArgumentException("Ligne " + numero
                        + " : les dates doivent respecter l'ordre des colonnes.");
                }
                precedente = dates[i];
            }
            cartes.add(new Carte(nom, responsable, dates));
        }
        return cartes;
    }

    private static void mesurer(List<Carte> cartes, String titre, int depart) {
        List<Long> durees = new ArrayList<>();
        for (Carte carte : cartes) {
            LocalDate debut = carte.dates()[depart];
            LocalDate fin = carte.dates()[COLONNES.length - 1];
            if (debut != null && fin != null) {
                long jours = ChronoUnit.DAYS.between(debut, fin);
                durees.add(jours);
                System.out.printf("%s | %s : %d j%n", titre, carte.nom(), jours);
            }
        }
        if (durees.isEmpty()) {
            System.out.printf("%s : non calculable (aucune carte avec une date de début et une date de fin).%n",
                titre);
            return;
        }
        double moyenne = durees.stream().mapToLong(Long::longValue).average().orElseThrow();
        System.out.printf(Locale.FRANCE, "%s moyen : %.1f j sur %d carte(s)%n",
            titre, moyenne, durees.size());
    }

    private static String diagramme(List<Carte> cartes, LocalDate debut, LocalDate fin) {
        int nombreJours = Math.toIntExact(ChronoUnit.DAYS.between(debut, fin)) + 1;
        int largeur = 800;
        int hauteur = 360;
        double pas = (double) largeur / nombreJours;
        double unite = (double) hauteur / Math.max(1, cartes.size());

        StringBuilder svg = new StringBuilder(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"980\" height=\"440\" "
            + "viewBox=\"0 0 980 440\" font-family=\"sans-serif\" font-size=\"12\">"
            + "<rect width=\"980\" height=\"440\" fill=\"white\"/>"
            + "<text x=\"40\" y=\"20\" font-size=\"16\">Diagramme de flux cumulé</text>");

        for (int jourIndex = 0; jourIndex < nombreJours; jourIndex++) {
            LocalDate jour = debut.plusDays(jourIndex);
            double base = hauteur;
            for (int colonne = COLONNES.length - 1; colonne >= 0; colonne--) {
                final int etape = colonne;
                long nombre = cartes.stream().filter(c -> c.colonneAu(jour) == etape).count();
                double h = nombre * unite;
                base -= h;
                if (h > 0) {
                    svg.append(String.format(Locale.ROOT,
                        "<rect x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\"/>",
                        40 + jourIndex * pas, base, Math.max(1, pas), h, COULEURS[colonne]));
                }
            }
        }

        for (int i = 0; i < COLONNES.length; i++) {
            svg.append("<rect x=\"855\" y=\"").append(42 + i * 23)
                .append("\" width=\"12\" height=\"12\" fill=\"")
                .append(COULEURS[i]).append("\"/>")
                .append("<text x=\"873\" y=\"").append(53 + i * 23)
                .append("\">").append(echapperXml(COLONNES[i])).append("</text>");
        }
        svg.append("<text x=\"40\" y=\"420\">").append(debut)
            .append("</text><text x=\"760\" y=\"420\">").append(fin)
            .append("</text><text x=\"8\" y=\"35\">")
            .append(cartes.size()).append(" cartes</text></svg>");
        return svg.toString();
    }

    private static String echapperXml(String valeur) {
        return valeur.replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }
}
