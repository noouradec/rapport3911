package domaine.reservations;

import generique.paiements.Paiement;

import java.time.LocalDateTime;

/** Réservation pas encore payée. Elle bloque sa place jusqu'à son échéance. */
public class ReservationEnAttente implements EtatReservation {

    private final Reservation reservation;

    public ReservationEnAttente(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public boolean estActive(LocalDateTime t) {
        return !estExpirer(t);
    }

    /** Passé l'échéance, la réservation passe à l'état expiré. */
    @Override
    public boolean estExpirer(LocalDateTime t) {
        if (t.isBefore(reservation.getDateHeureExpiration())) return false;
        reservation.setEtat(new ReservationExpiree());
        return true;
    }

    @Override
    public boolean estPayable(LocalDateTime t) {
        return !estExpirer(t);
    }

    @Override
    public void marquerPayee(Paiement p) {
        reservation.setEtat(new ReservationConfirmee());
    }
}
