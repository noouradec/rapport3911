package controleurs;

import domaine.exploitants.RegistreExploitants;
import domaine.localisation.RegistreLieux;
import domaine.reservations.RegistrePassagers;
import domaine.reservations.RegistreReservations;
import domaine.vehicules.RegistreVehicules;
import domaine.voyages.DatabaseSystemVoyage;
import domaine.voyages.RegistreVoyages;
import generique.paiements.AdaptateurBanque;
import generique.paiements.ServicePaiement;

/**
 * Regroupe les registres partagés par toutes les fenêtres. Il est créé une seule fois au lancement
 * et donné aux contrôleurs, qui y prennent les registres dont ils ont besoin.
 */
public class Systeme {

    private final RegistreVoyages voyages = new RegistreVoyages();
    private final DatabaseSystemVoyage sujet = new DatabaseSystemVoyage(voyages);
    private final RegistreLieux lieux = new RegistreLieux();
    private final RegistreExploitants exploitants = new RegistreExploitants();
    private final RegistreVehicules vehicules = new RegistreVehicules();
    private final RegistreReservations reservations = new RegistreReservations();
    private final RegistrePassagers passagers = new RegistrePassagers();
    private final ServicePaiement servicePaiement = new ServicePaiement(new AdaptateurBanque());

    public DatabaseSystemVoyage getSujet() { return sujet; }
    public RegistreVoyages getVoyages() { return voyages; }
    public RegistreLieux getLieux() { return lieux; }
    public RegistreExploitants getExploitants() { return exploitants; }
    public RegistreVehicules getVehicules() { return vehicules; }
    public RegistreReservations getReservations() { return reservations; }
    public RegistrePassagers getPassagers() { return passagers; }
    public ServicePaiement getServicePaiement() { return servicePaiement; }

    /** Prévient les vues que le catalogue a changé (patron Observateur). */
    public void notifierChangement() {
        sujet.setState(voyages);
    }
}
