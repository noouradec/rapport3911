package controleurs;

import domaine.voyages.FiltreItineraire;
import domaine.voyages.FiltreTrajet;
import domaine.voyages.FiltreVol;
import domaine.voyages.FiltreVoyage;

/** Crée le filtre qui correspond au genre de voyage recherché. */
public class CreateurFiltresVoyages {

    public FiltreVoyage creer(InfosRecherche i) {
        return switch (i.typeVoyage()) {
            case VOL -> new FiltreVol(i.codeOrigine(), i.codeDestination(), i.date(), i.typeSection());
            case TRAJET -> new FiltreTrajet(i.codeOrigine(), i.codeDestination(), i.date(), i.typeSection());
            case ITINERAIRE -> new FiltreItineraire(i.codeOrigine(), i.codeDestination(), i.date(), i.typeSection());
        };
    }
}
