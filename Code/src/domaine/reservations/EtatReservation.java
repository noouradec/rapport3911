package domaine.reservations;

import generique.paiements.Paiement;

import java.time.LocalDateTime;

/**
 * État d'une réservation (patron État). La réservation délègue à son état
 * au lieu de tester son statut avec des if.
 */
public interface EtatReservation {
    boolean estActive(LocalDateTime t);
    boolean estExpirer(LocalDateTime t);
    boolean estPayable(LocalDateTime t);
    void marquerPayee(Paiement p);
}
