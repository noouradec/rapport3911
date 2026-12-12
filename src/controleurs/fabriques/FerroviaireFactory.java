package controleurs.fabriques;

import controleurs.InfosExploitant;
import controleurs.InfosLieu;
import controleurs.InfosVoyage;
import domaine.exploitants.LigneTrain;
import domaine.exploitants.Exploitant;
import domaine.localisation.Gare;
import domaine.localisation.LieuTransport;
import domaine.vehicules.Train;
import domaine.vehicules.Vehicule;
import domaine.voyages.Trajet;

import java.util.List;

/** Fabrique concrète, unique (patron Singleton). */
public class FerroviaireFactory extends AbstractFactory {

    private static FerroviaireFactory instance;

    private FerroviaireFactory() { }

    public static FerroviaireFactory getInstance() {
        if (instance == null) instance = new FerroviaireFactory();
        return instance;
    }

    @Override
    public LigneTrain createExploitant(InfosExploitant i) {
        return new LigneTrain(i.code(), i.nom(), i.pleinTarif());
    }

    @Override
    public Gare createLieuTransport(InfosLieu i) {
        return new Gare(i.code(), i.ville());
    }

    @Override
    public Train createVehicule(String code) {
        return new Train(code);
    }

    @Override
    public Trajet createVoyage(InfosVoyage i, Exploitant exploitant, Vehicule vehicule, List<LieuTransport> lieux) {
        LigneTrain e = exiger(exploitant, LigneTrain.class, "Un trajet est exploité par une ligne de train.");
        Train v = exiger(vehicule, Train.class, "Un trajet utilise un train.");
        List<Gare> l = exigerTous(lieux, Gare.class, "Un trajet passe seulement par des gares");
        return new Trajet(i.numero(), i.dateHeureDepart(), i.dateHeureArrivee(), e, v, l);
    }
}
