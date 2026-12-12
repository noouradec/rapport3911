package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;

import java.util.List;

/** Donne la première place libre (cabines, ou client sans préférence). */
public class AttributionSansPriorite extends StrategieAttributionSiege {
    @Override
    public Place choisirPlace(List<Place> places, Priorite preference) {
        return places.isEmpty() ? null : places.get(0);
    }
}
