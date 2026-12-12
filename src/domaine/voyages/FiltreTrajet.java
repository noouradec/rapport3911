package domaine.voyages;

import java.time.LocalDate;

/** Un trajet convient s'il passe par l'origine puis, plus loin, par la destination. */
public class FiltreTrajet extends FiltreVoyage {

    public FiltreTrajet(String codeOrigine, String codeDestination, LocalDate date, String typeSection) {
        super(codeOrigine, codeDestination, date, typeSection);
    }

    @Override protected TypeVoyage getType() { return TypeVoyage.TRAJET; }

    @Override
    protected boolean lieuxCorrespondent(Voyage v) {
        int o = vide(getCodeOrigine()) ? 0 : position(v, getCodeOrigine());
        int d = vide(getCodeDestination()) ? v.getLieux().size() - 1 : position(v, getCodeDestination());
        return o >= 0 && d >= 0 && o < d;
    }
}
