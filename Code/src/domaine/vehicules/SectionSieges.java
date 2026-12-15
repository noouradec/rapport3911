package domaine.vehicules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Section d'avion ou de train : des rangées de sièges selon une disposition. */
public abstract class SectionSieges extends Section {

    private final Disposition disposition;
    private final List<Place> sieges = new ArrayList<>();

    protected SectionSieges(Vehicule vehicule, Disposition disposition, int nombrePlaces,
                            double pourcentage, PolitiqueTarif politique) {
        super(vehicule, pourcentage, politique);
        if (disposition == Disposition.AUCUNE) {
            throw new IllegalArgumentException("Une section de sièges doit avoir une disposition.");
        }
        this.disposition = disposition;
        String colonnes = disposition.getColonnes();
        for (int i = 0; i < nombrePlaces; i++) {
            sieges.add(new Siege(this, i / colonnes.length() + 1, colonnes.charAt(i % colonnes.length())));
        }
    }

    @Override public Disposition getDisposition() { return disposition; }
    @Override public List<Place> getPlaces() { return Collections.unmodifiableList(sieges); }
}
