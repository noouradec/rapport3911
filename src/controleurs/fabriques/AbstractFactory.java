package controleurs.fabriques;

import controleurs.InfosExploitant;
import controleurs.InfosLieu;
import controleurs.InfosVoyage;
import domaine.exploitants.Exploitant;
import domaine.exploitants.TypeExploitant;
import domaine.localisation.LieuTransport;
import domaine.localisation.TypeLieu;
import domaine.vehicules.Vehicule;
import domaine.voyages.TypeVoyage;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique abstraite : une fabrique par mode de transport (aérien, ferroviaire, croisière).
 * Elle crée des objets d'une même famille (ex. une compagnie aérienne, un aéroport, un avion et un vol).
 */
public abstract class AbstractFactory {

    public abstract Exploitant createExploitant(InfosExploitant infosExploitant);

    public abstract LieuTransport createLieuTransport(InfosLieu infosLieu);

    public abstract Vehicule createVehicule(String code);

    /** Les objets reçus doivent être de la même famille que la fabrique. */
    public abstract domaine.voyages.Voyage createVoyage(InfosVoyage infosVoyage, Exploitant exploitant,
                                                        Vehicule vehicule, List<LieuTransport> lieux);

    public static AbstractFactory pour(TypeVoyage t) {
        return switch (t) {
            case VOL -> AerienFactory.getInstance();
            case TRAJET -> FerroviaireFactory.getInstance();
            case ITINERAIRE -> CroisiereFactory.getInstance();
        };
    }

    public static AbstractFactory pour(TypeLieu t) {
        return switch (t) {
            case AEROPORT -> AerienFactory.getInstance();
            case GARE -> FerroviaireFactory.getInstance();
            case PORT -> CroisiereFactory.getInstance();
        };
    }

    public static AbstractFactory pour(TypeExploitant t) {
        return switch (t) {
            case COMPAGNIE_AERIENNE -> AerienFactory.getInstance();
            case LIGNE_TRAIN -> FerroviaireFactory.getInstance();
            case COMPAGNIE_CROISIERE -> CroisiereFactory.getInstance();
        };
    }

    /** Vérifie qu'un objet reçu est bien de la famille de la fabrique. */
    protected static <T> T exiger(Object o, Class<T> classe, String message) {
        if (!classe.isInstance(o)) throw new IllegalArgumentException(message);
        return classe.cast(o);
    }

    protected static <T> List<T> exigerTous(List<?> lieux, Class<T> classe, String message) {
        List<T> res = new ArrayList<>();
        for (Object l : lieux) res.add(exiger(l, classe, message + " (" + ((LieuTransport) l).getCode() + ")"));
        return res;
    }
}
