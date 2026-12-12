package domaine.reservations;

import domaine.voyages.Voyage;
import generique.registres.Registre;

import java.time.LocalDateTime;
import java.util.List;

public class RegistreReservations extends Registre<Reservation> {

    private int prochainNumero = 1000;

    @Override
    protected String cle(Reservation r) { return r.getNumeroReservation(); }

    public String nouveauNumero() {
        return "R" + prochainNumero++;
    }

    /** Réservations qui bloquent une place de ce voyage au moment t. */
    public List<Reservation> actives(Voyage v, LocalDateTime t) {
        return selectionner(r -> r.getVoyage() == v && r.estActive(t));
    }

    public List<Reservation> enAttente() {
        return selectionner(r -> r.getStatut() == StatutReservation.EN_ATTENTE);
    }

    public List<Reservation> duVoyage(Voyage v) {
        return selectionner(r -> r.getVoyage() == v);
    }

    /** Un passager ne peut avoir qu'une réservation confirmée par voyage. */
    public boolean existeConfirmee(Voyage v, String numeroPasseport) {
        return !selectionner(r -> r.getVoyage() == v && r.getStatut() == StatutReservation.CONFIRMEE
                && r.getPassager() != null && r.getPassager().getNumeroPasseport().equalsIgnoreCase(numeroPasseport))
                .isEmpty();
    }
}
