package controleurs;

import controleurs.fabriques.AbstractFactory;
import domaine.reservations.RegistreReservations;
import domaine.vehicules.ConfigurationSection;
import domaine.vehicules.Disposition;
import domaine.vehicules.RegistreVehicules;
import domaine.vehicules.Section;
import domaine.vehicules.Vehicule;
import domaine.voyages.CatalogueVoyages;
import domaine.voyages.TypeVoyage;
import domaine.voyages.Voyage;

import java.util.ArrayList;
import java.util.List;

public class ControleurSection {

    private final Systeme systeme;
    private final RegistreVehicules vehicules;
    private final CatalogueVoyages catalogue;
    private final RegistreReservations reservations;

    public ControleurSection(Systeme systeme) {
        this.systeme = systeme;
        this.vehicules = systeme.getVehicules();
        this.catalogue = systeme.getVoyages();
        this.reservations = systeme.getReservations();
    }

    /** Configure les sections d'un véhicule. Le genre sert seulement si le véhicule est nouveau. */
    public void configurerSections(TypeVoyage genre, String codeVehicule, List<InfosSection> sections) {
        if (codeVehicule == null || codeVehicule.isBlank()) throw new IllegalArgumentException("Le code du véhicule est obligatoire.");
        List<ConfigurationSection> config = new ArrayList<>();
        for (InfosSection s : sections) {
            config.add(new ConfigurationSection(s.typeSection().charAt(0), Disposition.valueOf(s.disposition()),
                    s.nombrePlaces(), s.pourcentagePleinTarif(), s.capaciteMaxParCabine()));
        }
        Vehicule v = vehicules.trouver(codeVehicule);
        if (v == null) {
            v = AbstractFactory.pour(genre).createVehicule(codeVehicule);
            v.configurerSections(config);
            vehicules.ajouter(v);
        } else {
            verifierSansReservation(v);
            v.configurerSections(config);
        }
        systeme.notifierChangement();
    }

    public List<InfosSection> consulterSections(String codeVehicule) {
        List<InfosSection> res = new ArrayList<>();
        Vehicule v = vehicules.trouver(codeVehicule);
        if (v == null) return res;
        for (Section s : v.getSections()) {
            res.add(new InfosSection(String.valueOf(s.getType().getCode()), s.getDisposition().name(),
                    s.getNombrePlaces(), s.getPourcentagePleinTarif(), s.getCapaciteMaxParCabine()));
        }
        return res;
    }

    /** Remet la configuration d'avant (annulation). Une liste vide retire le véhicule. */
    public void restaurerSections(String codeVehicule, List<InfosSection> sections) {
        Vehicule v = vehicules.trouver(codeVehicule);
        if (v == null) return;
        if (sections.isEmpty()) {
            if (!catalogue.selectionner(voy -> voy.getVehicule() == v).isEmpty()) {
                throw new IllegalArgumentException("Le véhicule " + codeVehicule + " est utilisé par un voyage.");
            }
            vehicules.retirer(codeVehicule);
            systeme.notifierChangement();
        } else {
            configurerSections(genreDe(codeVehicule), codeVehicule, sections);
        }
    }

    public List<String> listerVehicules() {
        List<String> codes = new ArrayList<>();
        for (Vehicule v : vehicules.tous()) codes.add(v.getCode());
        return codes;
    }

    /** Genre de voyage qu'un véhicule peut faire, ou null s'il n'existe pas. */
    public TypeVoyage genreDe(String codeVehicule) {
        Vehicule v = vehicules.trouver(codeVehicule);
        if (v == null) return null;
        return switch (v.getGenre()) {
            case AVION -> TypeVoyage.VOL;
            case TRAIN -> TypeVoyage.TRAJET;
            case PAQUEBOT -> TypeVoyage.ITINERAIRE;
        };
    }

    /** On ne peut pas changer les places d'un véhicule tant que des clients y ont réservé. */
    private void verifierSansReservation(Vehicule v) {
        for (Voyage voyage : catalogue.selectionner(voy -> voy.getVehicule() == v)) {
            if (!reservations.duVoyage(voyage).isEmpty()) {
                throw new IllegalArgumentException("Le véhicule " + v.getCode() + " a déjà des places réservées.");
            }
        }
    }
}
