package commandes;

import controleurs.ControleurLieu;
import controleurs.InfosLieu;
import domaine.localisation.TypeLieu;
import generique.execution.CommandeAnnulable;

public class CommandeModifierLieu implements CommandeAnnulable {
    private final ControleurLieu recepteur;
    private final TypeLieu type;
    private final String code;
    private final InfosLieu nouvellesInfos;
    private InfosLieu anciennesInfos;

    public CommandeModifierLieu(ControleurLieu recepteur, TypeLieu type, String code, InfosLieu nouvellesInfos) {
        this.recepteur = recepteur; this.type = type; this.code = code; this.nouvellesInfos = nouvellesInfos;
    }

    @Override public void execute() {
        anciennesInfos = recepteur.rechercherLieu(type, code);
        recepteur.modifierLieu(type, code, nouvellesInfos);
    }

    @Override public void unexecute() {
        recepteur.modifierLieu(type, nouvellesInfos.code(), anciennesInfos);
    }
}
