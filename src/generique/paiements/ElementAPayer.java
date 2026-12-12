package generique.paiements;

import java.time.LocalDateTime;

/** Ce qu'on peut payer avec ServicePaiement (ici, une réservation). */
public interface ElementAPayer {
    double getMontantAPayer();
    boolean estPayable(LocalDateTime t);
    void marquerPayee(Paiement p);
}
