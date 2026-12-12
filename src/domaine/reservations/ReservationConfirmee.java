package domaine.reservations;

import generique.paiements.Paiement;

import java.time.LocalDateTime;

/** Réservation payée : la place est gardée pour de bon. */
public class ReservationConfirmee implements EtatReservation {

    @Override public boolean estActive(LocalDateTime t) { return true; }
    @Override public boolean estExpirer(LocalDateTime t) { return false; }
    @Override public boolean estPayable(LocalDateTime t) { return false; }

    @Override
    public void marquerPayee(Paiement p) {
        throw new IllegalArgumentException("Cette réservation est déjà payée.");
    }
}
