package commandes;

import controleurs.ControleurLieu;
import controleurs.InfosLieu;
import domaine.localisation.TypeLieu;
import generique.execution.CommandeAnnulable;

public class CommandeCreerLieu implements CommandeAnnulable {
    private final ControleurLieu recepteur;
    private final TypeLieu type;
    private final InfosLieu infos;

    public CommandeCreerLieu(ControleurLieu recepteur, TypeLieu type, InfosLieu infos) {
        this.recepteur = recepteur; this.type = type; this.infos = infos;
    }

    @Override public void execute()   { recepteur.creerLieu(type, infos); }
    @Override public void unexecute() { recepteur.supprimerLieu(type, infos.code()); }
}
