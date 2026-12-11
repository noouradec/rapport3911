package commandes;

import controleurs.ControleurExploitant;
import domaine.exploitants.TypeExploitant;
import generique.execution.CommandeAnnulable;

public class CommandeAssignerPleinTarif implements CommandeAnnulable {
    private final ControleurExploitant recepteur;
    private final TypeExploitant type;
    private final String code;
    private final double montant;
    private double ancienMontant;

    public CommandeAssignerPleinTarif(ControleurExploitant recepteur, TypeExploitant type, String code, double montant) {
        this.recepteur = recepteur; this.type = type; this.code = code; this.montant = montant;
    }

    @Override public void execute() {
        ancienMontant = recepteur.rechercherExploitant(type, code).pleinTarif();
        recepteur.assignerPleinTarif(type, code, montant);
    }

    @Override public void unexecute() { recepteur.assignerPleinTarif(type, code, ancienMontant); }
}
