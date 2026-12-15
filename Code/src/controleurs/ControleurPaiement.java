package controleurs;

import domaine.reservations.Passager;
import domaine.reservations.RegistrePassagers;
import domaine.reservations.RegistreReservations;
import domaine.reservations.Reservation;
import domaine.voyages.Voyage;
import generique.paiements.Paiement;
import generique.paiements.ServicePaiement;

import java.time.LocalDateTime;

public class ControleurPaiement {

    private final Systeme systeme;
    private final RegistreReservations reservations;
    private final RegistrePassagers passagers;
    private final ServicePaiement service;

    public ControleurPaiement(Systeme systeme) {
        this.systeme = systeme;
        this.reservations = systeme.getReservations();
        this.passagers = systeme.getPassagers();
        this.service = systeme.getServicePaiement();
    }

    public RecuPaiement payer(InfosPaiement infos) {
        LocalDateTime t = maintenant();
        Reservation reservation = reservations.trouver(infos.numeroReservation());
        if (reservation == null) throw new IllegalArgumentException("Réservation introuvable.");
        if (!reservation.estPayable(t)) throw new IllegalArgumentException("Réservation expirée ou déjà payée.");
        if (infos.noms().isBlank() || infos.numeroPasseport().isBlank()) {
            throw new IllegalArgumentException("Le nom et le passeport sont obligatoires.");
        }
        Voyage v = reservation.getVoyage();
        if (reservations.existeConfirmee(v, infos.numeroPasseport())) {
            throw new IllegalArgumentException("Une réservation confirmée existe déjà pour ce voyage.");
        }
        Paiement paiement = service.payer(reservation, infos.carte(), t);
        Passager passager = passagers.trouverParPasseport(infos.numeroPasseport());
        if (passager == null) {
            passager = new Passager(infos.noms(), infos.courriel(), infos.numeroPasseport());
            passagers.ajouter(passager);
        } else {
            passager.mettreAJour(infos.noms(), infos.courriel());
        }
        reservation.associerPassager(passager);
        systeme.notifierChangement();
        return new RecuPaiement(reservation.getNumeroReservation(), paiement.getMontant(), paiement.getNumeroConfirmation());
    }

    public LocalDateTime maintenant() {
        return LocalDateTime.now();
    }
}
