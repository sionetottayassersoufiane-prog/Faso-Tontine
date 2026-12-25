package domaine.modele;

public record RecuConsulte(Recu recu, boolean annule) {
    public String etat() {
        return annule ? "Annulé / corrigé" : "Paiement confirmé";
    }
}
