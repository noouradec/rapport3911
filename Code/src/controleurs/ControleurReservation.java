package controleurs;

import domaine.reservations.AttributionAvecPriorite;
import domaine.reservations.AttributionSansPriorite;
import domaine.reservations.RegistreReservations;
import domaine.reservations.Reservation;
import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Place;
import domaine.vehicules.Priorite;
import domaine.vehicules.TypeSection;
import domaine.voyages.CatalogueVoyages;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;
import java.util.List;

public class ControleurReservation {

    private final Systeme systeme;
    private final CatalogueVoyages catalogue;
    private final RegistreReservations reservations;
    private final ServiceDisponibilite disponibilite;

    public ControleurReservation(Systeme systeme) {
        this.systeme = systeme;
        this.catalogue = systeme.getVoyages();
        this.reservations = systeme.getReservations();
        this.disponibilite = new ServiceDisponibilite(reservations);
    }

    public DetailsReservation reserver(String numeroVoyage, String typeSection, Priorite preference) {
        LocalDateTime t = maintenant();
        Voyage voyage = catalogue.trouver(numeroVoyage);
        if (voyage == null) throw new IllegalArgumentException("Voyage introuvable : " + numeroVoyage);
        TypeSection type = voyage.trouverTypeSection(typeSection);
        if (type == null) throw new IllegalArgumentException("Ce voyage n'a pas de section " + typeSection + ".");
        List<Place> placesLibres = disponibilite.getPlacesDisponibles(voyage, type, t);
        disponibilite.setStrategy(preference == Priorite.AUCUNE
                ? new AttributionSansPriorite() : new AttributionAvecPriorite());
        Place place = disponibilite.choisirPlace(placesLibres, preference);
        if (place == null) throw new IllegalArgumentException("Aucune place disponible pour cette sélection.");
        Reservation reservation = new Reservation(reservations.nouveauNumero(), voyage, place, preference, t);
        reservations.ajouter(reservation);
        systeme.notifierChangement();   // les autres vues voient la place prise
        return new DetailsReservation(reservation.getNumeroReservation(), voyage.getNumero(), place.getCode(),
                reservation.getMontantAPayer(), reservation.getDateHeureExpiration());
    }

    public LocalDateTime maintenant() {
        return LocalDateTime.now();
    }
}
