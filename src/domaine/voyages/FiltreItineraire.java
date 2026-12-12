package domaine.voyages;

import java.time.LocalDate;

/** Une croisière part de son port d'origine ; la « destination » est un port où elle fait escale. */
public class FiltreItineraire extends FiltreVoyage {

    public FiltreItineraire(String codeOrigine, String codeDestination, LocalDate date, String typeSection) {
        super(codeOrigine, codeDestination, date, typeSection);
    }

    @Override protected TypeVoyage getType() { return TypeVoyage.ITINERAIRE; }

    @Override
    protected boolean lieuxCorrespondent(Voyage v) {
        return (vide(getCodeOrigine()) || v.getOrigine().getCode().equalsIgnoreCase(getCodeOrigine()))
                && (vide(getCodeDestination()) || position(v, getCodeDestination()) > 0);
    }
}
