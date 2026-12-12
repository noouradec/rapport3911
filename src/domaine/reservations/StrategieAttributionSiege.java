package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;

import java.util.List;

/** Stratégie (patron Stratégie) : choisit la place à donner parmi les places libres. */
public abstract class StrategieAttributionSiege {
    /** @return la place choisie, ou null s'il n'y en a aucune */
    public abstract Place choisirPlace(List<Place> places, Priorite preference);
}
