package controleurs.fabriques;

import controleurs.InfosExploitant;
import controleurs.InfosLieu;
import controleurs.InfosVoyage;
import domaine.exploitants.CompagnieCroisiere;
import domaine.exploitants.Exploitant;
import domaine.localisation.Port;
import domaine.localisation.LieuTransport;
import domaine.vehicules.Paquebot;
import domaine.vehicules.Vehicule;
import domaine.voyages.Itineraire;

import java.util.List;

/** Fabrique concrète, unique (patron Singleton). */
public class CroisiereFactory extends AbstractFactory {

    private static CroisiereFactory instance;

    private CroisiereFactory() { }

    public static CroisiereFactory getInstance() {
        if (instance == null) instance = new CroisiereFactory();
        return instance;
    }

    @Override
    public CompagnieCroisiere createExploitant(InfosExploitant i) {
        return new CompagnieCroisiere(i.code(), i.nom(), i.pleinTarif());
    }

    @Override
    public Port createLieuTransport(InfosLieu i) {
        return new Port(i.code(), i.ville());
    }

    @Override
    public Paquebot createVehicule(String code) {
        return new Paquebot(code);
    }

    @Override
    public Itineraire createVoyage(InfosVoyage i, Exploitant exploitant, Vehicule vehicule, List<LieuTransport> lieux) {
        CompagnieCroisiere e = exiger(exploitant, CompagnieCroisiere.class, "Un itinéraire est exploité par une compagnie de croisière.");
        Paquebot v = exiger(vehicule, Paquebot.class, "Un itinéraire utilise un paquebot.");
        List<Port> l = exigerTous(lieux, Port.class, "Un itinéraire passe seulement par des ports");
        return new Itineraire(i.numero(), i.dateHeureDepart(), i.dateHeureArrivee(), e, v, l);
    }
}
