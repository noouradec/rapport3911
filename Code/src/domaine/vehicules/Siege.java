package domaine.vehicules;

public class Siege extends Place {

    private final SectionSieges section;
    private final int numeroRangee;
    private final char lettreColonne;

    public Siege(SectionSieges section, int numeroRangee, char lettreColonne) {
        this.section = section;
        this.numeroRangee = numeroRangee;
        this.lettreColonne = lettreColonne;
    }

    @Override public Section getSection() { return section; }
    public int getNumeroRangee() { return numeroRangee; }
    public char getLettreColonne() { return lettreColonne; }

    @Override
    public String getCode() { return section.getType().getCode() + "-" + numeroRangee + lettreColonne; }

    @Override
    public boolean correspondA(Priorite preference) {
        return switch (preference) {
            case FENETRE -> section.getDisposition().estFenetre(lettreColonne);
            case AILE -> section.getDisposition().estAllee(lettreColonne);
            case AUCUNE -> true;
        };
    }
}
