package domaine.voyages;

import domaine.exploitants.CompagnieAerienne;
import domaine.localisation.Aeroport;
import domaine.vehicules.Avion;

import java.time.LocalDateTime;
import java.util.List;

public class Vol extends Voyage {

    private final CompagnieAerienne compagnie;
    private final Avion avion;
    private final Aeroport origine;
    private final Aeroport destination;

    public Vol(String numero, LocalDateTime depart, LocalDateTime arrivee, CompagnieAerienne compagnie, Avion avion,
               Aeroport origine, Aeroport destination) {
        super(numero, depart, arrivee);
        if (origine == destination) throw new IllegalArgumentException("L'origine et la destination doivent être différentes.");
        this.compagnie = compagnie;
        this.avion = avion;
        this.origine = origine;
        this.destination = destination;
    }

    @Override public Avion getVehicule() { return avion; }
    @Override public CompagnieAerienne getExploitant() { return compagnie; }
    @Override public TypeVoyage getType() { return TypeVoyage.VOL; }
    @Override public List<Aeroport> getLieux() { return List.of(origine, destination); }

    @Override
    public void accepter(Visiteur v) { v.visiterVol(this); }
}
