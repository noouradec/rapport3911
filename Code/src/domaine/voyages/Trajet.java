package domaine.voyages;

import domaine.exploitants.LigneTrain;
import domaine.localisation.Gare;
import domaine.vehicules.Train;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Trajet extends Voyage {

    private final LigneTrain ligne;
    private final Train train;
    private final List<ArretGare> arrets = new ArrayList<>();

    public Trajet(String numero, LocalDateTime depart, LocalDateTime arrivee, LigneTrain ligne, Train train,
                  List<Gare> gares) {
        super(numero, depart, arrivee);
        if (gares.size() < 2) throw new IllegalArgumentException("Un trajet passe par au moins 2 gares.");
        this.ligne = ligne;
        this.train = train;
        for (int i = 0; i < gares.size(); i++) arrets.add(new ArretGare(gares.get(i), i + 1));
    }

    @Override public Train getVehicule() { return train; }
    @Override public LigneTrain getExploitant() { return ligne; }
    @Override public TypeVoyage getType() { return TypeVoyage.TRAJET; }

    public List<ArretGare> getArrets() { return List.copyOf(arrets); }

    @Override
    public List<Gare> getLieux() {
        List<Gare> gares = new ArrayList<>();
        for (ArretGare a : arrets) gares.add(a.gare());
        return gares;
    }

    @Override
    public void accepter(Visiteur v) { v.visiterTrajet(this); }
}
