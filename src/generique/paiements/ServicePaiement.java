package generique.paiements;

import java.time.LocalDateTime;

public class ServicePaiement {

    private final ProcesseurPaiement processeur;

    public ServicePaiement(ProcesseurPaiement processeur) {
        this.processeur = processeur;
    }

    /** Fait autoriser le montant par la banque, crée le paiement et le rattache à l'élément. */
    public Paiement payer(ElementAPayer element, String carte, LocalDateTime t) {
        double montant = element.getMontantAPayer();
        ResultatAutorisation resultat = processeur.autoriser(montant, carte);
        if (!resultat.accepte()) {
            throw new IllegalArgumentException("Paiement refusé : vérifiez le numéro de carte.");
        }
        Paiement paiement = new Paiement(t, montant, resultat.numeroConfirmation());
        element.marquerPayee(paiement);
        return paiement;
    }
}
