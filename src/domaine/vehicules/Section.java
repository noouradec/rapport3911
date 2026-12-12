package domaine.vehicules;

import java.util.List;

public abstract class Section {

    private final Vehicule vehicule;
    private final double pourcentagePleinTarif;
    private final PolitiqueTarif politique;

    protected Section(Vehicule vehicule, double pourcentagePleinTarif, PolitiqueTarif politique) {
        this.vehicule = vehicule;
        this.pourcentagePleinTarif = pourcentagePleinTarif;
        this.politique = politique;
    }

    public abstract TypeSection getType();
    public abstract List<Place> getPlaces();
    public abstract Disposition getDisposition();

    public Vehicule getVehicule() { return vehicule; }
    public double getPourcentagePleinTarif() { return pourcentagePleinTarif; }
    public int getNombrePlaces() { return getPlaces().size(); }

    /** Prix calculé à partir du plein tarif de l'exploitant du véhicule. */
    public double getPrix() {
        if (vehicule.getExploitant() == null) return 0;
        return politique.calculerPrix(vehicule.getExploitant().getPleinTarif(), pourcentagePleinTarif);
    }

    public int getCapaciteMaxParCabine() { return 0; }
}
