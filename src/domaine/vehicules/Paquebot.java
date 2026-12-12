package domaine.vehicules;

public class Paquebot extends Vehicule {

    public Paquebot(String code) {
        super(code);
    }

    @Override
    public GenreVehicule getGenre() { return GenreVehicule.PAQUEBOT; }

    @Override
    protected TypeSection[] typesPermis() { return TypeSectionPaquebot.values(); }

    @Override
    protected Section creerSection(TypeSection type, ConfigurationSection c) {
        return new SectionPaquebot(this, (TypeSectionPaquebot) type, c.nombrePlaces(), c.capaciteMaxParCabine(), c.pourcentagePleinTarif(), politique);
    }
}
