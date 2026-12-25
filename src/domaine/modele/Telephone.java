package domaine.modele;

public final class Telephone {
    private Telephone() {
    }

    public static String valider(String numero) {
        String net = numero == null ? "" : numero.replace(" ", "");
        if (!net.matches("[0-9]{8}")) {
            throw new RegleViolee("RG01", "Le téléphone doit avoir exactement 8 chiffres.");
        }
        return net;
    }
}
