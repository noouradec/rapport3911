package generique.paiements;

import java.time.LocalDateTime;

public class Paiement {

    private final LocalDateTime dateHeure;
    private final double montant;
    private final String numeroConfirmation;

    public Paiement(LocalDateTime dateHeure, double montant, String numeroConfirmation) {
        this.dateHeure = dateHeure;
        this.montant = montant;
        this.numeroConfirmation = numeroConfirmation;
    }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public double getMontant() { return montant; }
    public String getNumeroConfirmation() { return numeroConfirmation; }
}
