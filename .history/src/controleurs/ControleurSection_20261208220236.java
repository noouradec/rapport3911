package controleurs;

import temporaire.BaseTemporaire;

import java.util.ArrayList;
import java.util.List;

/**
 * TEMPORAIRE. Ecarts avec le diagramme : configurerSections ne prend qu'une
 * liste, et consulterSections est ajoutee pour que la commande puisse garder
 * l'ancienne configuration et la remettre a l'annulation.
 */
public class ControleurSection {

    private final BaseTemporaire base = BaseTemporaire.get();

    public void configurerSections(String codeVehicule, List<InfosSection> sections) {
        if (codeVehicule.isBlank()) throw new IllegalArgumentException("Le code du vehicule est obligatoire.");
        if (sections.isEmpty()) throw new IllegalArgumentException("Ajoutez au moins une section.");
        List<BaseTemporaire.Section> ss = new ArrayList<>();
        for (InfosSection s : sections) {
            if (s.nombrePlaces() <= 0) throw new IllegalArgumentException("Le nombre de places doit etre positif.");
            ss.add(new BaseTemporaire.Section(s.typeSection(), s.disposition(), s.nombrePlaces(),
                    s.pourcentagePleinTarif(), s.capaciteMaxParCabine()));
        }
        base.vehicules.put(codeVehicule, ss);
        base.changement();
    }

    public List<InfosSection> consulterSections(String codeVehicule) {
        List<InfosSection> res = new ArrayList<>();
        for (BaseTemporaire.Section s : base.vehicules.getOrDefault(codeVehicule, List.of())) {
            res.add(new InfosSection(s.type, s.disposition, s.places, s.pourcentage, s.capacite));
        }
        return res;
    }

    /** Remet la configuration d'avant (utilisee par l'annulation). Une liste vide retire le vehicule. */
    public void restaurerSections(String codeVehicule, List<InfosSection> sections) {
        if (sections.isEmpty()) {
            base.vehicules.remove(codeVehicule);
            base.changement();
        } else {
            configurerSections(codeVehicule, sections);
        }
    }
}
