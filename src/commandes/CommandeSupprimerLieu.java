package commandes;

import controleurs.ControleurLieu;
import controleurs.InfosLieu;
import domaine.localisation.TypeLieu;
import generique.execution.CommandeAnnulable;

public class CommandeSupprimerLieu implements CommandeAnnulable {
    private final ControleurLieu recepteur;
    private final TypeLieu type;
    private final String code;
    private InfosLieu ancienLieu;

    public CommandeSupprimerLieu(ControleurLieu recepteur, TypeLieu type, String code) {
        this.recepteur = recepteur; this.type = type; this.code = code;
    }

    @Override public void execute() {
        ancienLieu = recepteur.rechercherLieu(type, code);
        recepteur.supprimerLieu(type, code);
    }

    @Override public void unexecute() { recepteur.creerLieu(type, ancienLieu); }
}
