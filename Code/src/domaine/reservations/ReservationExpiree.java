package domaine.reservations;

import generique.paiements.Paiement;

import java.time.LocalDateTime;

/** Réservation pas payée à temps : sa place est libérée. */
public class ReservationExpiree implements EtatReservation {

    @Override public boolean estActive(LocalDateTime t) { return false; }
    @Override public boolean estExpirer(LocalDateTime t) { return true; }
    @Override public boolean estPayable(LocalDateTime t) { return false; }

    @Override
    public void marquerPayee(Paiement p) {
        throw new IllegalArgumentException("Cette réservation est expirée.");
    }
}
