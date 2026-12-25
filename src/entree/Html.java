package entree;

import domaine.modele.Sexe;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

final class Html {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Html() {
    }

    static String e(Object valeur) {
        return String.valueOf(valeur).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    static String fcfa(long montant) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(montant) + " FCFA";
    }

    static String date(LocalDateTime instant) {
        return instant.format(DATE);
    }

    static <T> String chaque(Collection<T> elements, Function<T, String> rendu) {
        return elements.stream().map(rendu).collect(Collectors.joining());
    }

    static String si(boolean condition, String contenu) {
        return condition ? contenu : "";
    }

    static String option(String valeur, String libelle, boolean choisie) {
        return "<option value=\"" + e(valeur) + "\"" + si(choisie, " selected") + ">" + e(libelle) + "</option>";
    }

    static String cache(String nom, Object valeur) {
        return "<input type=\"hidden\" name=\"" + nom + "\" value=\"" + e(valeur) + "\">";
    }

    static String bouton(String libelle, String classe) {
        return "<button class=\"" + classe + "\">" + e(libelle) + "</button>";
    }

    static String champ(String libelle, String attributs) {
        return "<label>" + e(libelle) + "<input " + attributs + "></label>";
    }

    static String champ(String libelle, String attributs, String aide) {
        return "<label>" + e(libelle) + "<input " + attributs + "><small>" + e(aide) + "</small></label>";
    }

    static String choixSexe(String libelle, Sexe choisi) {
        return "<fieldset class=\"segments\"><legend>" + e(libelle) + "</legend>"
                + chaque(List.of(Sexe.values()), s -> "<label><input type=\"radio\" name=\"sexe\" value=\"" + s.name()
                + "\" required" + si(s == choisi, " checked") + "><span>" + e(s.libelle()) + "</span></label>")
                + "</fieldset>";
    }

    static String initiales(String nom) {
        String[] mots = nom.trim().split("\\s+");
        String premier = mots[0].substring(0, mots[0].offsetByCodePoints(0, 1));
        String dernier = mots.length > 1
                ? mots[mots.length - 1].substring(0, mots[mots.length - 1].offsetByCodePoints(0, 1)) : "";
        return (premier + dernier).toUpperCase(Locale.FRENCH);
    }

    static String personne(String nom) {
        return "<span class=\"personne\"><span class=\"avatar t" + Math.floorMod(nom.hashCode(), 5)
                + "\" aria-hidden=\"true\">" + e(initiales(nom)) + "</span>" + e(nom) + "</span>";
    }

    static String sansAccents(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    static String tableau(String entetes, String lignes) {
        String[] titres = entetes.split("\\|");
        String tete = chaque(List.of(titres), t -> "<th>" + e(t) + "</th>");
        return "<div class=\"table\"><table><thead><tr>" + tete + "</tr></thead><tbody>" + etiqueter(titres, lignes)
                + "</tbody></table></div>";
    }

    private static String etiqueter(String[] titres, String lignes) {
        StringBuilder sortie = new StringBuilder();
        String[] rangees = lignes.split("(?=<tr>)");
        for (String rangee : rangees) {
            String[] cellules = rangee.split("<td>", -1);
            sortie.append(cellules[0]);
            for (int i = 1; i < cellules.length; i++) {
                String titre = i <= titres.length ? titres[i - 1] : "";
                sortie.append("<td data-titre=\"").append(e(titre)).append("\">").append(cellules[i]);
            }
        }
        return sortie.toString();
    }

    static String chiffre(String libelle, String valeur) {
        return "<div><small>" + e(libelle) + "</small><strong>" + e(valeur) + "</strong></div>";
    }

    static String jauge(long fait, long total, String texte) {
        return "<div class=\"avancement\"><span>" + e(texte) + "</span><progress value=\"" + fait + "\" max=\""
                + Math.max(1, total) + "\" aria-label=\"" + e(texte) + "\"></progress></div>";
    }
}
