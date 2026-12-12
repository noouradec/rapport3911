package domaine.vehicules;

public class Cabine extends Place {

    private final SectionPaquebot section;
    private final int numero;

    public Cabine(SectionPaquebot section, int numero) {
        this.section = section;
        this.numero = numero;
    }

    @Override public Section getSection() { return section; }

    @Override
    public String getCode() { return section.getType().getCode() + "-Cabine " + numero; }

    /** Pas de fenêtre ni d'allée pour une cabine : toutes conviennent. */
    @Override
    public boolean correspondA(Priorite preference) { return true; }
}
