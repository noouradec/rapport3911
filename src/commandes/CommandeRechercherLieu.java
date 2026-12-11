package commandes;

import controleurs.ControleurLieu;
import controleurs.InfosLieu;
import domaine.localisation.TypeLieu;
import generique.execution.Commande;

/** Consultation : ne modifie rien, donc non annulable. */
public class CommandeRechercherLieu implements Commande {
    private final ControleurLieu recepteur;
    private final TypeLieu type;
    private final String code;
    private InfosLieu resultat;

    public CommandeRechercherLieu(ControleurLieu recepteur, TypeLieu type, String code) {
        this.recepteur = recepteur; this.type = type; this.code = code;
    }

    @Override public void execute() { resultat = recepteur.rechercherLieu(type, code); }

    public InfosLieu getResultat() { return resultat; }
}
