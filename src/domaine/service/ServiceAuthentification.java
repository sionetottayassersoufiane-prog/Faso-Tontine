package domaine.service;

import domaine.modele.*;
import domaine.port.HacheurPin;
import java.time.LocalDateTime;

public class ServiceAuthentification {
    private static final int ESSAIS_MAX = 3;
    private static final int MINUTES_BLOCAGE = 15;

    private final Depots d;
    private final HacheurPin hacheur;

    public ServiceAuthentification(Depots d, HacheurPin hacheur) {
        this.d = d;
        this.hacheur = hacheur;
    }

    public void creerCompte(String telephone, String pin) {
        String numero = Telephone.valider(telephone);
        verifierFormat(pin);
        d.transaction().lancer(() -> {
            if (d.comptes().trouver(numero).isPresent()) {
                throw new RegleViolee("F4", "Un compte existe déjà pour ce numéro.");
            }
            d.comptes().enregistrer(new Compte(numero, hacheur.hacher(pin), 0, null));
        });
    }

    public String connecter(String telephone, String pin) {
        String numero = Telephone.valider(telephone);
        String refus = d.transaction().executer(() -> essayer(numero, pin));
        if (refus != null) {
            throw new AccesRefuse("RG11", refus);
        }
        return numero;
    }

    public void changerPin(String telephone, String ancien, String nouveau) {
        connecter(telephone, ancien);
        verifierFormat(nouveau);
        d.transaction().lancer(() ->
                d.comptes().enregistrer(new Compte(telephone, hacheur.hacher(nouveau), 0, null)));
    }

    private String essayer(String numero, String pin) {
        Compte compte = d.comptes().trouver(numero).orElse(null);
        if (compte == null) {
            return "Numéro ou code PIN incorrect.";
        }
        LocalDateTime maintenant = d.horloge().maintenant();
        if (compte.bloqueJusqua() != null && maintenant.isBefore(compte.bloqueJusqua())) {
            return "Compte bloqué. Réessayez dans quelques minutes.";
        }
        if (pin != null && hacheur.verifier(pin, compte.empreintePin())) {
            d.comptes().enregistrer(new Compte(numero, compte.empreintePin(), 0, null));
            return null;
        }
        int echecs = compte.echecs() + 1;
        if (echecs >= ESSAIS_MAX) {
            d.comptes().enregistrer(new Compte(numero, compte.empreintePin(), 0,
                    maintenant.plusMinutes(MINUTES_BLOCAGE)));
            return "Trois codes erronés : compte bloqué 15 minutes.";
        }
        d.comptes().enregistrer(new Compte(numero, compte.empreintePin(), echecs, null));
        return "Numéro ou code PIN incorrect.";
    }

    private static void verifierFormat(String pin) {
        if (pin == null || !pin.matches("[0-9]{4}")) {
            throw new RegleViolee("F4", "Le code PIN doit avoir 4 chiffres.");
        }
    }
}
