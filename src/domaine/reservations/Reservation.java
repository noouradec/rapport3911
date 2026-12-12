package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;
import domaine.voyages.Voyage;
import generique.paiements.ElementAPayer;
import generique.paiements.Paiement;

import java.time.LocalDateTime;

/** Place réservée sur un voyage. Le client a 24 h pour la payer, sinon elle expire. */
public class Reservation implements ElementAPayer {

    public static final int HEURES_POUR_PAYER = 24;

    private final String numeroReservation;
    private final Voyage voyage;
    private final Place place;
    private final Priorite preference;
    private final LocalDateTime dateHeureCreation;
    private final LocalDateTime dateHeureExpiration;
    private EtatReservation etat;
    private Passager passager;
    private Paiement paiement;

    public Reservation(String numeroReservation, Voyage voyage, Place place, Priorite preference, LocalDateTime t) {
        this.numeroReservation = numeroReservation;
        this.voyage = voyage;
        this.place = place;
        this.preference = preference;
        this.dateHeureCreation = t;
        this.dateHeureExpiration = t.plusHours(HEURES_POUR_PAYER);
        this.etat = new ReservationEnAttente(this);
    }

    public String getNumeroReservation() { return numeroReservation; }
    public Voyage getVoyage() { return voyage; }
    public Place getPlace() { return place; }
    public Priorite getPreference() { return preference; }
    public LocalDateTime getDateHeureCreation() { return dateHeureCreation; }
    public LocalDateTime getDateHeureExpiration() { return dateHeureExpiration; }
    public Passager getPassager() { return passager; }
    public Paiement getPaiement() { return paiement; }

    /** Changement d'état, fait par l'état lui-même (patron État). */
    void setEtat(EtatReservation etat) {
        this.etat = etat;
    }

    public boolean estConfirmee() {
        return paiement != null;
    }

    public boolean estExpirer(LocalDateTime t) {
        return etat.estExpirer(t);
    }

    /** Une réservation active bloque sa place : payée, ou pas encore expirée. */
    public boolean estActive(LocalDateTime t) {
        return etat.estActive(t);
    }

    public void associerPassager(Passager p) {
        this.passager = p;
    }

    @Override
    public double getMontantAPayer() {
        return place.getPrix();
    }

    @Override
    public boolean estPayable(LocalDateTime t) {
        return etat.estPayable(t);
    }

    @Override
    public void marquerPayee(Paiement p) {
        etat.marquerPayee(p);
        this.paiement = p;
    }
}
