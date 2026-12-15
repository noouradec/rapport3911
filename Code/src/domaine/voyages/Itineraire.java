package domaine.voyages;

import domaine.exploitants.CompagnieCroisiere;
import domaine.localisation.Port;
import domaine.vehicules.Paquebot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Itineraire extends Voyage {

    private final CompagnieCroisiere compagnie;
    private final Paquebot paquebot;
    private final List<EscalePortuaire> escales = new ArrayList<>();

    public Itineraire(String numero, LocalDateTime depart, LocalDateTime arrivee, CompagnieCroisiere compagnie,
                      Paquebot paquebot, List<Port> ports) {
        super(numero, depart, arrivee);
        if (ports.size() < 2) throw new IllegalArgumentException("Un itinéraire passe par au moins 2 ports.");
        this.compagnie = compagnie;
        this.paquebot = paquebot;
        for (int i = 0; i < ports.size(); i++) escales.add(new EscalePortuaire(ports.get(i), i + 1));
    }

    @Override public Paquebot getVehicule() { return paquebot; }
    @Override public CompagnieCroisiere getExploitant() { return compagnie; }
    @Override public TypeVoyage getType() { return TypeVoyage.ITINERAIRE; }

    public List<EscalePortuaire> getEscales() { return List.copyOf(escales); }

    @Override
    public List<Port> getLieux() {
        List<Port> ports = new ArrayList<>();
        for (EscalePortuaire e : escales) ports.add(e.port());
        return ports;
    }

    @Override
    public void accepter(Visiteur v) { v.visiterItineraire(this); }
}
