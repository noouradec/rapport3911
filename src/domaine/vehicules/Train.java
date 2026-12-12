package domaine.vehicules;

public class Train extends Vehicule {

    public Train(String code) {
        super(code);
    }

    @Override
    public GenreVehicule getGenre() { return GenreVehicule.TRAIN; }

    @Override
    protected TypeSection[] typesPermis() { return TypeSectionTrain.values(); }

    @Override
    protected Section creerSection(TypeSection type, ConfigurationSection c) {
        return new SectionTrain(this, (TypeSectionTrain) type, c.disposition(), c.nombrePlaces(), c.pourcentagePleinTarif(), politique);
    }
}
