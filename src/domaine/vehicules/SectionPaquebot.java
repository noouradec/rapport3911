package domaine.vehicules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Section d'un paquebot : des cabines, avec un nombre maximal de passagers par cabine. */
public class SectionPaquebot extends Section {

    private final TypeSectionPaquebot type;
    private final int capaciteMaxParCabine;
    private final List<Place> cabines = new ArrayList<>();

    public SectionPaquebot(Vehicule vehicule, TypeSectionPaquebot type, int nombreCabines, int capaciteMaxParCabine,
                           double pourcentage, PolitiqueTarif politique) {
        super(vehicule, pourcentage, politique);
        if (capaciteMaxParCabine <= 0) throw new IllegalArgumentException("La capacité d'une cabine doit être positive.");
        this.type = type;
        this.capaciteMaxParCabine = capaciteMaxParCabine;
        for (int i = 1; i <= nombreCabines; i++) cabines.add(new Cabine(this, i));
    }

    @Override public TypeSection getType() { return type; }
    @Override public Disposition getDisposition() { return Disposition.AUCUNE; }
    @Override public List<Place> getPlaces() { return Collections.unmodifiableList(cabines); }
    @Override public int getCapaciteMaxParCabine() { return capaciteMaxParCabine; }
}
