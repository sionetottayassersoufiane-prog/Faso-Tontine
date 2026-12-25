package domaine.port;

public interface HacheurPin {
    String hacher(String pin);

    boolean verifier(String pin, String empreinte);
}
