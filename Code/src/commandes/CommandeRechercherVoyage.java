package commandes;

import controleurs.ControleurVoyage;
import controleurs.InfosVoyage;
import domaine.voyages.TypeVoyage;
import generique.execution.Commande;

/** Consultation : ne modifie rien, donc non annulable. */
public class CommandeRechercherVoyage implements Commande {
    private final ControleurVoyage recepteur;
    private final TypeVoyage type;
    private final String identifiantVoyage;
    private InfosVoyage resultat;

    public CommandeRechercherVoyage(ControleurVoyage recepteur, TypeVoyage type, String identifiantVoyage) {
        this.recepteur = recepteur; this.type = type; this.identifiantVoyage = identifiantVoyage;
    }

    @Override public void execute() { resultat = recepteur.rechercherVoyage(type, identifiantVoyage); }

    public InfosVoyage getResultat() { return resultat; }
}
