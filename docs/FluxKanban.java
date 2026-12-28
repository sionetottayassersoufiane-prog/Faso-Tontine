import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.*;

/** Calcule les mesures du journal Trello sans inventer de dates absentes. */
public class FluxKanban {
    private static final List<String> COLONNES = List.of("À faire", "Analyse", "En cours (limite 2)", "Revue (limite 2)", "Test", "Terminé");
    private static final String[] COULEURS = {"#cbd5e1", "#a78bfa", "#60a5fa", "#facc15", "#fb923c", "#22c55e"};
    private record Evenement(Instant date, String carte, String action, String avant, String apres) {}
    private static final class Carte {
        final Instant creation;
        Instant debut, actif, fin;
        String colonne;
        Carte(Instant creation, String colonne) { this.creation=creation; this.colonne=colonne; }
    }
    private static List<String> lireCsv(String ligne) {
        List<String> valeurs=new ArrayList<>();
        StringBuilder champ=new StringBuilder();
        boolean cite=false;
        for(int i=0;i<ligne.length();i++){
            char ch=ligne.charAt(i);
            if(ch=='"'){
                if(cite && i+1<ligne.length() && ligne.charAt(i+1)=='"'){champ.append('"');i++;}
                else cite=!cite;
            } else if(ch==';'&&!cite){valeurs.add(champ.toString());champ.setLength(0);}
            else champ.append(ch);
        }
        if(cite)throw new IllegalArgumentException("Guillemet CSV non fermé");
        valeurs.add(champ.toString());return valeurs;
    }
    private static int[] effectifs(Map<String,Carte> cartes){
        int[] n=new int[COLONNES.size()];
        for(Carte c:cartes.values())n[COLONNES.indexOf(c.colonne)]++;
        return n;
    }
    private static double heures(Instant a,Instant b){
        if(b.isBefore(a))throw new IllegalArgumentException("Durée négative");
        return Duration.between(a,b).toMillis()/3600000.0;
    }
    private static void mesure(String nom,List<Double> d){
        if(d.isEmpty())System.out.println(nom+" : non calculable (0 carte)");
        else System.out.printf(Locale.FRANCE,"%s : %.2f h (%d cartes)%n",nom,d.stream().mapToDouble(x->x).average().orElseThrow(),d.size());
    }
    public static void main(String[] args)throws Exception{
        if(args.length>2)throw new IllegalArgumentException("Usage : java docs/FluxKanban.java [journal.csv] [diagramme.svg]");
        Path journal=Path.of(args.length>0?args[0]:"docs/kanban-preuves/historique.csv");
        List<String> lignes=Files.readAllLines(journal,StandardCharsets.UTF_8);
        if(lignes.isEmpty()||!lireCsv(lignes.get(0)).equals(List.of("horodatage_UTC","carte","action","avant","apres")))throw new IllegalArgumentException("En-tête du journal non reconnu");
        Map<String,Carte> cartes=new LinkedHashMap<>();
        Map<LocalDate,int[]> jours=new TreeMap<>();
        Instant precedent=null;
        LocalDate premier=null,courant=null;
        int creations=0,deplacements=0;
        for(int i=1;i<lignes.size();i++){
            if(lignes.get(i).isBlank())continue;
            List<String> ch=lireCsv(lignes.get(i));
            if(ch.size()!=5)throw new IllegalArgumentException("Ligne invalide : "+(i+1));
            Evenement e=new Evenement(Instant.parse(ch.get(0)),ch.get(1),ch.get(2),ch.get(3),ch.get(4));
            if(!COLONNES.contains(e.apres())||(precedent!=null&&e.date().isBefore(precedent)))throw new IllegalArgumentException("Événement invalide : "+e);
            LocalDate jour=e.date().atOffset(ZoneOffset.UTC).toLocalDate();
            if(premier==null){premier=jour;courant=jour;}
            while(courant.isBefore(jour)){jours.put(courant,effectifs(cartes));courant=courant.plusDays(1);}
            Carte c=cartes.get(e.carte());
            if(e.action().equals("création")){
                if(c!=null||!e.avant().isEmpty())throw new IllegalArgumentException("Création incohérente : "+e);
                c=new Carte(e.date(),e.apres());cartes.put(e.carte(),c);creations++;
            }else if(e.action().equals("déplacement")){
                if(c==null||!c.colonne.equals(e.avant()))throw new IllegalArgumentException("Déplacement incohérent : "+e);
                c.colonne=e.apres();deplacements++;
            }else throw new IllegalArgumentException("Action inconnue : "+e.action());
            if(c.colonne.startsWith("En cours")&&c.debut==null)c.debut=e.date();
            if((c.colonne.startsWith("En cours")||c.colonne.startsWith("Revue")||c.colonne.equals("Test"))&&c.actif==null)c.actif=e.date();
            if(c.colonne.equals("Terminé"))c.fin=e.date();
            precedent=e.date();
        }
        if(courant!=null)jours.put(courant,effectifs(cartes));
        List<Double> lead=new ArrayList<>(),cycle=new ArrayList<>(),actif=new ArrayList<>();
        for(Carte c:cartes.values())if(c.colonne.equals("Terminé")){
            lead.add(heures(c.creation,c.fin));
            if(c.debut!=null)cycle.add(heures(c.debut,c.fin));
            if(c.actif!=null)actif.add(heures(c.actif,c.fin));
        }
        System.out.printf("%d événements (%d créations, %d déplacements), %d cartes.%n",creations+deplacements,creations,deplacements,cartes.size());
        mesure("Lead time moyen",lead);mesure("Cycle time strict moyen",cycle);mesure("Délai actif observé moyen (remplacement)",actif);
        System.out.println("Période observée : "+(premier==null?"aucune":premier+" à "+courant)+". Aucune date antérieure n'est imputée.");
        for(var x:jours.entrySet())System.out.println(x.getKey()+" : "+Arrays.toString(x.getValue()));
        if(!jours.isEmpty()&&args.length>1){
            Path sortie=Path.of(args[1]);
            if(sortie.toAbsolutePath().normalize().equals(journal.toAbsolutePath().normalize()))throw new IllegalArgumentException("La sortie ne doit pas remplacer le journal");
            Files.writeString(sortie,diagramme(jours,cartes.size()),StandardCharsets.UTF_8);
        }
    }
    private static String diagramme(Map<LocalDate,int[]> jours,int total){
        double pas=720.0/jours.size(),u=340.0/Math.max(total,1);
        StringBuilder s=new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 1000 520\" font-family=\"sans-serif\" font-size=\"13\"><rect width=\"1000\" height=\"520\" fill=\"white\"/><text x=\"30\" y=\"28\" font-size=\"21\" font-weight=\"bold\">Faso Tontine : flux cumulé observé</text><text x=\"30\" y=\"50\">Journal Trello ; aucune imputation avant la première observation.</text>");
        int j=0;
        for(var e:jours.entrySet()){
            double y=420,x=50+j*pas;
            for(int c=COLONNES.size()-1;c>=0;c--){double h=e.getValue()[c]*u;y-=h;s.append(String.format(Locale.ROOT,"<rect x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\"/>",x,y,pas-1,h,COULEURS[c]));}
            s.append(String.format(Locale.ROOT,"<text x=\"%.2f\" y=\"444\" text-anchor=\"middle\">%s</text>",x+pas/2,e.getKey()));j++;
        }
        for(int c=0;c<COLONNES.size();c++)s.append("<rect x=\"790\" y=\"").append(90+c*30).append("\" width=\"14\" height=\"14\" fill=\"").append(COULEURS[c]).append("\"/><text x=\"811\" y=\"").append(102+c*30).append("\">").append(COLONNES.get(c)).append("</text>");
        return s.append("<path d=\"M50 75V420H770\" stroke=\"#334155\" fill=\"none\"/><text x=\"17\" y=\"82\">").append(total).append("</text><text x=\"28\" y=\"423\">0</text></svg>").toString();
    }
}
