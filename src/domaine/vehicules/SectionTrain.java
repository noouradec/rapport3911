package domaine.vehicules;

public class SectionTrain extends SectionSieges {

    private final TypeSectionTrain type;

    public SectionTrain(Vehicule vehicule, TypeSectionTrain type, Disposition disposition, int nombrePlaces,
                       double pourcentage, PolitiqueTarif politique) {
        super(vehicule, disposition, nombrePlaces, pourcentage, politique);
        this.type = type;
    }

    @Override public TypeSection getType() { return type; }
}
