package domaine.modele;

public class RegleViolee extends RuntimeException {
    private final String regle;

    public RegleViolee(String regle, String message) {
        super(message);
        this.regle = regle;
    }

    public String regle() {
        return regle;
    }
}
