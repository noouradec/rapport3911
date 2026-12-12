package controleurs.fabriques;

import controleurs.InfosExploitant;
import controleurs.InfosLieu;
import controleurs.InfosVoyage;
import domaine.exploitants.CompagnieAerienne;
import domaine.exploitants.Exploitant;
import domaine.localisation.Aeroport;
import domaine.localisation.LieuTransport;
import domaine.vehicules.Avion;
import domaine.vehicules.Vehicule;
import domaine.voyages.Vol;

import java.util.List;

/** Fabrique concrète, unique (patron Singleton). */
public class AerienFactory extends AbstractFactory {

    private static AerienFactory instance;

    private AerienFactory() { }

    public static AerienFactory getInstance() {
        if (instance == null) instance = new AerienFactory();
        return instance;
    }

    @Override
    public CompagnieAerienne createExploitant(InfosExploitant i) {
        return new CompagnieAerienne(i.code(), i.nom(), i.pleinTarif());
    }

    @Override
    public Aeroport createLieuTransport(InfosLieu i) {
        return new Aeroport(i.code(), i.ville());
    }

    @Override
    public Avion createVehicule(String code) {
        return new Avion(code);
    }

    @Override
    public Vol createVoyage(InfosVoyage i, Exploitant exploitant, Vehicule vehicule, List<LieuTransport> lieux) {
        CompagnieAerienne e = exiger(exploitant, CompagnieAerienne.class, "Un vol est exploité par une compagnie aérienne.");
        Avion v = exiger(vehicule, Avion.class, "Un vol utilise un avion.");
        List<Aeroport> l = exigerTous(lieux, Aeroport.class, "Un vol passe seulement par des aéroports");
        if (l.size() != 2) throw new IllegalArgumentException("Un vol a exactement une origine et une destination.");
        return new Vol(i.numero(), i.dateHeureDepart(), i.dateHeureArrivee(), e, v, l.get(0), l.get(1));
    }
}
