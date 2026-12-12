package domaine.voyages;

import java.time.LocalDate;

public class FiltreVol extends FiltreVoyage {

    public FiltreVol(String codeOrigine, String codeDestination, LocalDate date, String typeSection) {
        super(codeOrigine, codeDestination, date, typeSection);
    }

    @Override protected TypeVoyage getType() { return TypeVoyage.VOL; }

    @Override
    protected boolean lieuxCorrespondent(Voyage v) {
        return (vide(getCodeOrigine()) || v.getOrigine().getCode().equalsIgnoreCase(getCodeOrigine()))
                && (vide(getCodeDestination()) || v.getDestination().getCode().equalsIgnoreCase(getCodeDestination()));
    }
}
