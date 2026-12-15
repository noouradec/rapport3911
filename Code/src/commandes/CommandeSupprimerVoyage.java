package commandes;

import controleurs.ControleurVoyage;
import controleurs.InfosVoyage;
import domaine.voyages.TypeVoyage;
import generique.execution.CommandeAnnulable;

public class CommandeSupprimerVoyage implements CommandeAnnulable {
    private final ControleurVoyage recepteur;
    private final TypeVoyage type;
    private final String identifiantVoyage;
    private InfosVoyage ancienVoyage;

    public CommandeSupprimerVoyage(ControleurVoyage recepteur, TypeVoyage type, String identifiantVoyage) {
        this.recepteur = recepteur; this.type = type; this.identifiantVoyage = identifiantVoyage;
    }

    @Override public void execute() {
        ancienVoyage = recepteur.rechercherVoyage(type, identifiantVoyage);
        recepteur.supprimerVoyage(type, identifiantVoyage);
    }

    @Override public void unexecute() { recepteur.creerVoyage(type, ancienVoyage); }
}
