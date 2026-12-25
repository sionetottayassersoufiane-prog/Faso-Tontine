package domaine.service;

import domaine.modele.*;
import domaine.port.HacheurPin;
import java.time.LocalDate;
import java.util.List;

public class ServiceTontines {
    private final Depots d;
    private final HacheurPin hacheur;

    public ServiceTontines(Depots d, HacheurPin hacheur) {
        this.d = d;
        this.hacheur = hacheur;
    }

    public Tontine creer(String telephone, String nomPresidente, Sexe sexe, String nom, long montant,
                         Periodicite periodicite, int maxMembres, LocalDate dateDebut) {
        Tontine brouillon = new Tontine(0, nom, montant, periodicite, maxMembres, dateDebut);
        if (dateDebut.isBefore(d.horloge().maintenant().toLocalDate())) {
            throw new RegleViolee("F1", "La date de début ne peut pas être dans le passé.");
        }
        return d.transaction().executer(() -> {
            Tontine t = d.tontines().creer(brouillon);
            d.membres().ajouter(new Membre(0, t.id(), nomPresidente, telephone, Role.PRESIDENTE, true, "SMS", "", sexe));
            return t;
        });
    }

    public Membre inscrire(long tontineId, long acteurId, String nom, String telephone, Sexe sexe, Role role,
                           String pin) {
        return d.transaction().executer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.presidente(d, tontineId, acteurId);
            Tontine t = Gardien.tontine(d, tontineId);
            if (Gardien.cycleCommence(d, t)) {
                throw new RegleViolee("RG04", "Le cycle a commencé : les inscriptions sont closes.");
            }
            List<Membre> membres = d.membres().deLaTontine(tontineId);
            if (membres.stream().filter(Membre::actif).count() >= t.maxMembres()) {
                throw new RegleViolee("RG04", "Le nombre maximal de membres est atteint.");
            }
            Membre nouveau = new Membre(0, tontineId, nom, Telephone.valider(telephone), role, true, "SMS", "", sexe);
            verifierTelephoneLibre(membres, nouveau);
            verifierRoleUnique(membres, nouveau);
            if (pin != null && !pin.isBlank()) {
                enregistrerPinInitial(nouveau.telephone(), pin);
            }
            annulerOrdre(tontineId, acteurId, "Inscription de " + nouveau.nom());
            return d.membres().ajouter(nouveau);
        });
    }

    public void modifier(long tontineId, long acteurId, long membreId, String nom, String telephone, Sexe sexe,
                         Role role) {
        avantLeCycle(tontineId, acteurId, () -> {
            Membre ancien = Gardien.membreDe(d, tontineId, membreId);
            Membre nouveau = ancien.avecIdentite(nom, Telephone.valider(telephone))
                    .avecSexe(sexe).avecRole(role);
            List<Membre> membres = d.membres().deLaTontine(tontineId);
            if (ancien.role() == Role.PRESIDENTE && role != Role.PRESIDENTE) {
                throw new RegleViolee("F1", "La personne qui préside la tontine garde ce rôle.");
            }
            if (!ancien.telephone().equals(nouveau.telephone())) {
                verifierTelephoneLibre(membres, nouveau);
                d.comptes().trouver(ancien.telephone()).ifPresent(c -> {
                    if (d.comptes().trouver(nouveau.telephone()).isEmpty()) {
                        d.comptes().enregistrer(new Compte(nouveau.telephone(), c.empreintePin(), 0, null));
                    }
                });
            }
            verifierRoleUnique(membres, nouveau);
            d.membres().modifier(nouveau);
        });
    }

    public void desactiver(long tontineId, long acteurId, long membreId) {
        avantLeCycle(tontineId, acteurId, () -> {
            Membre m = Gardien.membreDe(d, tontineId, membreId);
            if (m.role() == Role.PRESIDENTE) {
                throw new RegleViolee("F1", "La personne qui préside la tontine ne peut pas être désactivée.");
            }
            d.membres().modifier(m.desactive());
            annulerOrdre(tontineId, acteurId, "Désactivation de " + m.nom());
        });
    }

    public void choisirCanal(long membreId, String canal, String email) {
        if (email != null && email.length() > 120) {
            throw new RegleViolee("F6", "Adresse e-mail trop longue.");
        }
        d.transaction().lancer(() -> {
            Membre m = d.membres().trouver(membreId)
                    .orElseThrow(() -> new RegleViolee("F1", "Membre introuvable."));
            d.membres().modifier(m.avecPreference(canal, email));
        });
    }

    public void choisirSexe(long membreId, Sexe sexe) {
        d.transaction().lancer(() -> {
            Membre m = d.membres().trouver(membreId)
                    .orElseThrow(() -> new RegleViolee("F1", "Membre introuvable."));
            d.membres().modifier(m.avecSexe(sexe));
        });
    }

    public boolean cycleCommence(long tontineId, long acteurId) {
        return Gardien.cycleCommence(d, tontine(tontineId, acteurId));
    }

    public Tontine tontine(long tontineId, long acteurId) {
        Gardien.acteur(d, tontineId, acteurId);
        return Gardien.tontine(d, tontineId);
    }

    public List<Membre> membres(long tontineId, long acteurId) {
        Membre acteur = Gardien.acteur(d, tontineId, acteurId);
        return d.membres().deLaTontine(tontineId).stream()
                .map(m -> acteur.role() != Role.MEMBRE || m.id() == acteur.id() ? m : m.masque())
                .toList();
    }

    public List<Membre> adhesions(String telephone) {
        return d.membres().parTelephone(telephone).stream().filter(Membre::actif).toList();
    }

    private void enregistrerPinInitial(String telephone, String pin) {
        if (!pin.matches("[0-9]{4}")) {
            throw new RegleViolee("F4", "Le code PIN doit avoir 4 chiffres. Vous pouvez aussi laisser le champ vide.");
        }
        if (d.comptes().trouver(telephone).isEmpty() || d.membres().parTelephone(telephone).isEmpty()) {
            d.comptes().enregistrer(new Compte(telephone, hacheur.hacher(pin), 0, null));
        }
    }

    private void annulerOrdre(long tontineId, long acteurId, String cause) {
        if (d.tours().deLaTontine(tontineId).isEmpty()) {
            return;
        }
        d.tours().remplacer(tontineId, List.of());
        d.journalOrdre().ajouter(new TraceOrdre(tontineId, acteurId, d.horloge().maintenant(),
                "Ordre annulé. " + cause));
    }

    private void avantLeCycle(long tontineId, long acteurId, Runnable action) {
        d.transaction().lancer(() -> {
            d.tontines().verrouiller(tontineId);
            Gardien.presidente(d, tontineId, acteurId);
            if (Gardien.cycleCommence(d, Gardien.tontine(d, tontineId))) {
                throw new RegleViolee("F1", "Le cycle a commencé : les membres ne sont plus modifiables.");
            }
            action.run();
        });
    }

    private static void verifierTelephoneLibre(List<Membre> membres, Membre candidat) {
        boolean pris = membres.stream()
                .anyMatch(m -> m.id() != candidat.id() && m.telephone().equals(candidat.telephone()));
        if (pris) {
            throw new RegleViolee("RG02", "Ce numéro est déjà utilisé dans cette tontine.");
        }
    }

    private static void verifierRoleUnique(List<Membre> membres, Membre candidat) {
        if (candidat.role() == Role.MEMBRE) {
            return;
        }
        boolean pris = membres.stream()
                .anyMatch(m -> m.id() != candidat.id() && m.actif() && m.role() == candidat.role());
        if (pris) {
            throw new RegleViolee("F1", "Ce rôle est déjà attribué.");
        }
    }
}
