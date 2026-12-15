package domaine.voyages;

import generique.registres.Specification;

import java.time.LocalDate;

/** Critères de recherche du client. Une valeur vide ou null veut dire « peu importe ». */
public abstract class FiltreVoyage implements Specification<Voyage> {

    private final String codeOrigine;
    private final String codeDestination;
    private final LocalDate date;
    private final String typeSection;

    protected FiltreVoyage(String codeOrigine, String codeDestination, LocalDate date, String typeSection) {
        this.codeOrigine = codeOrigine;
        this.codeDestination = codeDestination;
        this.date = date;
        this.typeSection = typeSection;
    }

    @Override
    public boolean estSatisfaitePar(Voyage v) {
        return v.getType() == getType()
                && (date == null || v.getDateHeureDepart().toLocalDate().equals(date))
                && (vide(typeSection) || v.trouverTypeSection(typeSection) != null)
                && lieuxCorrespondent(v);
    }

    protected abstract TypeVoyage getType();

    /** Origine et destination, selon le genre de voyage. */
    protected abstract boolean lieuxCorrespondent(Voyage v);

    protected String getCodeOrigine() { return codeOrigine; }
    protected String getCodeDestination() { return codeDestination; }

    protected static boolean vide(String s) { return s == null || s.isBlank(); }

    /** Position du lieu dans le voyage, ou -1. */
    protected static int position(Voyage v, String code) {
        for (int i = 0; i < v.getLieux().size(); i++) {
            if (v.getLieux().get(i).getCode().equalsIgnoreCase(code)) return i;
        }
        return -1;
    }
}
