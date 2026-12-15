package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;

import java.util.List;

/** Donne la première place libre qui respecte la préférence (fenêtre ou allée), sinon la première libre. */
public class AttributionAvecPriorite implements StrategieAttributionSiege {
    @Override
    public Place choisirPlace(List<Place> places, Priorite preference) {
        for (Place p : places) {
            if (p.correspondA(preference)) return p;
        }
        return places.isEmpty() ? null : places.get(0);
    }
}
