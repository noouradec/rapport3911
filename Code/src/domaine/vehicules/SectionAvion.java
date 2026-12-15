package domaine.vehicules;

public class SectionAvion extends SectionSieges {

    private final TypeSectionAvion type;

    public SectionAvion(Vehicule vehicule, TypeSectionAvion type, Disposition disposition, int nombrePlaces,
                       double pourcentage, PolitiqueTarif politique) {
        super(vehicule, disposition, nombrePlaces, pourcentage, politique);
        this.type = type;
    }

    @Override public TypeSection getType() { return type; }
}
