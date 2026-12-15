package commandes;

import controleurs.ControleurVoyage;
import controleurs.InfosVoyage;
import domaine.voyages.TypeVoyage;
import generique.execution.CommandeAnnulable;

public class CommandeModifierVoyage implements CommandeAnnulable {
    private final ControleurVoyage recepteur;
    private final TypeVoyage type;
    private final String identifiantVoyage;
    private final InfosVoyage nouvellesInfos;
    private InfosVoyage anciennesInfos;

    public CommandeModifierVoyage(ControleurVoyage recepteur, TypeVoyage type, String identifiantVoyage, InfosVoyage nouvellesInfos) {
        this.recepteur = recepteur; this.type = type; this.identifiantVoyage = identifiantVoyage; this.nouvellesInfos = nouvellesInfos;
    }

    @Override public void execute() {
        anciennesInfos = recepteur.rechercherVoyage(type, identifiantVoyage);
        recepteur.modifierVoyage(type, nouvellesInfos, identifiantVoyage);
    }

    @Override public void unexecute() {
        recepteur.modifierVoyage(type, anciennesInfos, nouvellesInfos.numero());
    }
}
