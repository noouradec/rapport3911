package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;
import domaine.vehicules.TypeSection;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Contexte du patron Stratégie : calcule les places libres, puis laisse sa stratégie en choisir une. */
public class ServiceDisponibilite {

    private final RegistreReservations reservations;
    protected StrategieAttributionSiege strategy = new AttributionSansPriorite();

    public ServiceDisponibilite(RegistreReservations reservations) {
        this.reservations = reservations;
    }

    public void setStrategy(StrategieAttributionSiege strategy) {
        this.strategy = strategy;
    }

    public List<Place> getPlacesDisponibles(Voyage v, TypeSection type, LocalDateTime t) {
        return exclurePlacesReservees(v.getPlaces(type), reservations.actives(v, t));
    }

    public Place choisirPlace(List<Place> places, Priorite preference) {
        return strategy.choisirPlace(places, preference);
    }

    List<Place> exclurePlacesReservees(List<Place> places, List<Reservation> actives) {
        Set<Place> prises = new HashSet<>();
        for (Reservation r : actives) prises.add(r.getPlace());
        List<Place> libres = new ArrayList<>();
        for (Place p : places) {
            if (!prises.contains(p)) libres.add(p);
        }
        return libres;
    }
}
