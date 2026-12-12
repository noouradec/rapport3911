package domaine.vehicules;

public class Avion extends Vehicule {

    public Avion(String code) {
        super(code);
    }

    @Override
    public GenreVehicule getGenre() { return GenreVehicule.AVION; }

    @Override
    protected TypeSection[] typesPermis() { return TypeSectionAvion.values(); }

    @Override
    protected Section creerSection(TypeSection type, ConfigurationSection c) {
        return new SectionAvion(this, (TypeSectionAvion) type, c.disposition(), c.nombrePlaces(), c.pourcentagePleinTarif(), politique);
    }
}
