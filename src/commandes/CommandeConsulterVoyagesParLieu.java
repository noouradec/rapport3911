package commandes;

import controleurs.ControleurConsultation;
import domaine.localisation.TypeLieu;
import domaine.voyages.Voyage;
import generique.execution.Commande;

import java.util.List;

/** Consultation : ne modifie rien, donc non annulable. */
public class CommandeConsulterVoyagesParLieu implements Commande {
    private final ControleurConsultation recepteur;
    private final TypeLieu typeLieu;
    private final String codeLieu;
    private List<Voyage> resultat = List.of();

    public CommandeConsulterVoyagesParLieu(ControleurConsultation recepteur, TypeLieu typeLieu, String codeLieu) {
        this.recepteur = recepteur; this.typeLieu = typeLieu; this.codeLieu = codeLieu;
    }

    @Override public void execute() { resultat = recepteur.consulterVoyagesParLieu(typeLieu, codeLieu); }

    public List<Voyage> getResultat() { return resultat; }
}
