package domaine.reservations;

import domaine.vehicules.Place;
import domaine.vehicules.Priorite;

import java.util.List;

/** Stratégie (patron Stratégie) : choisit la place à donner parmi les places libres. */
public interface StrategieAttributionSiege {
    /** @return la place choisie, ou null s'il n'y en a aucune */
    Place choisirPlace(List<Place> places, Priorite preference);
}
