package commandes;

import controleurs.ControleurSection;
import controleurs.InfosSection;
import generique.execution.CommandeAnnulable;

import java.util.List;

public class CommandeConfigurerSections implements CommandeAnnulable {
    private final ControleurSection recepteur;
    private final String codeVehicule;
    private final List<InfosSection> sections;
    private List<InfosSection> anciennesSections;

    public CommandeConfigurerSections(ControleurSection recepteur, String codeVehicule, List<InfosSection> sections) {
        this.recepteur = recepteur; this.codeVehicule = codeVehicule; this.sections = List.copyOf(sections);
    }

    @Override public void execute() {
        anciennesSections = recepteur.consulterSections(codeVehicule);
        recepteur.configurerSections(codeVehicule, sections);
    }

    @Override public void unexecute() { recepteur.restaurerSections(codeVehicule, anciennesSections); }
}
