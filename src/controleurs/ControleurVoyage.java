package controleurs;

import controleurs.fabriques.AbstractFactory;
import domaine.exploitants.Exploitant;
import domaine.exploitants.RegistreExploitants;
import domaine.localisation.LieuTransport;
import domaine.localisation.RegistreLieux;
import domaine.reservations.RegistreReservations;
import domaine.vehicules.RegistreVehicules;
import domaine.vehicules.Vehicule;
import domaine.voyages.RegistreVoyages;
import domaine.voyages.TypeVoyage;
import domaine.voyages.Voyage;

import java.util.ArrayList;
import java.util.List;

public class ControleurVoyage {

    private final Systeme systeme;
    private final RegistreVoyages voyages;
    private final RegistreLieux lieux;
    private final RegistreVehicules vehicules;
    private final RegistreExploitants exploitants;
    private final RegistreReservations reservations;

    public ControleurVoyage(Systeme systeme) {
        this.systeme = systeme;
        this.voyages = systeme.getVoyages();
        this.lieux = systeme.getLieux();
        this.vehicules = systeme.getVehicules();
        this.exploitants = systeme.getExploitants();
        this.reservations = systeme.getReservations();
    }

    public Voyage creerVoyage(TypeVoyage typeVoyage, InfosVoyage infos) {
        Voyage v = construire(typeVoyage, infos);
        voyages.ajouter(v);
        if (v.getVehicule().getExploitant() == null) v.getVehicule().setExploitant(v.getExploitant());
        systeme.notifierChangement();
        return v;
    }

    public InfosVoyage rechercherVoyage(TypeVoyage typeVoyage, String identifiantVoyage) {
        Voyage v = trouver(typeVoyage, identifiantVoyage);
        List<String> codes = new ArrayList<>();
        for (LieuTransport l : v.getLieux()) codes.add(l.getCode());
        return new InfosVoyage(v.getNumero(), v.getExploitant().getCode(), v.getVehicule().getCode(), codes,
                v.getDateHeureDepart(), v.getDateHeureArrivee());
    }

    public void modifierVoyage(TypeVoyage typeVoyage, InfosVoyage nouvellesInformations, String identifiantVoyage) {
        Voyage ancien = trouver(typeVoyage, identifiantVoyage);
        verifierSansReservation(ancien);
        Voyage nouveau = construire(typeVoyage, nouvellesInformations);
        if (!identifiantVoyage.equalsIgnoreCase(nouveau.getNumero()) && voyages.contient(nouveau.getNumero())) {
            throw new IllegalArgumentException("Le numéro " + nouveau.getNumero() + " existe déjà.");
        }
        voyages.retirer(identifiantVoyage);
        voyages.ajouter(nouveau);
        systeme.notifierChangement();
    }

    public void supprimerVoyage(TypeVoyage typeVoyage, String identifiantVoyage) {
        verifierSansReservation(trouver(typeVoyage, identifiantVoyage));
        voyages.retirer(identifiantVoyage);
        systeme.notifierChangement();
    }

    private Voyage trouver(TypeVoyage type, String id) {
        Voyage v = voyages.trouver(id);
        if (v == null || v.getType() != type) throw new IllegalArgumentException("Voyage introuvable : " + type + " " + id);
        return v;
    }

    /** Un voyage déjà réservé ne peut plus être changé : les places des clients en dépendent. */
    private void verifierSansReservation(Voyage v) {
        if (!reservations.duVoyage(v).isEmpty()) {
            throw new IllegalArgumentException("Le voyage " + v.getNumero() + " a déjà des réservations.");
        }
    }

    private Voyage construire(TypeVoyage type, InfosVoyage i) {
        if (i.numero() == null || !i.numero().matches("[A-Z0-9]{2,10}")) {
            throw new IllegalArgumentException("Le numéro du voyage a 2 à 10 lettres ou chiffres.");
        }
        Exploitant e = exploitants.trouver(i.codeExploitant());
        if (e == null) throw new IllegalArgumentException("Exploitant introuvable : " + i.codeExploitant());
        Vehicule ve = vehicules.trouver(i.codeVehicule());
        if (ve == null) throw new IllegalArgumentException("Véhicule introuvable : " + i.codeVehicule());
        if (ve.getExploitant() != null && ve.getExploitant() != e) {
            throw new IllegalArgumentException("Le véhicule " + ve.getCode() + " appartient à " + ve.getExploitant().getNom() + ".");
        }
        List<LieuTransport> l = new ArrayList<>();
        for (String code : i.codesLieux()) {
            LieuTransport lieu = lieux.trouver(code);
            if (lieu == null) throw new IllegalArgumentException("Lieu introuvable : " + code);
            l.add(lieu);
        }
        return AbstractFactory.pour(type).createVoyage(i, e, ve, l);
    }
}
