package commandes;

import controleurs.ControleurVoyage;
import controleurs.InfosVoyage;
import domaine.voyages.TypeVoyage;
import generique.execution.CommandeAnnulable;

public class CommandeCreerVoyage implements CommandeAnnulable {
    private final ControleurVoyage recepteur;
    private final TypeVoyage type;
    private final InfosVoyage infos;

    public CommandeCreerVoyage(ControleurVoyage recepteur, TypeVoyage type, InfosVoyage infos) {
        this.recepteur = recepteur; this.type = type; this.infos = infos;
    }

    @Override public void execute()   { recepteur.creerVoyage(type, infos); }
    @Override public void unexecute() { recepteur.supprimerVoyage(type, infos.numero()); }
}
