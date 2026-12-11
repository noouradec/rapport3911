package controleurs;

import temporaire.BaseTemporaire;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** TEMPORAIRE : signature du design, corps a remplacer (CatalogueVoyages, FiltreVoyage, Memento). */
public class ControleurRecherche {

    private final BaseTemporaire base = BaseTemporaire.get();

    public List<DetailsVoyage> rechercher(InfosRecherche demande) {
        LocalDateTime t = LocalDateTime.now();
        List<DetailsVoyage> res = new ArrayList<>();
        for (BaseTemporaire.Voyage v : base.voyages.values()) {
            if (v.type != demande.typeVoyage()) continue;
            String origine = v.lieux.get(0), destination = v.lieux.get(v.lieux.size() - 1);
            if (!demande.codeOrigine().isBlank() && !origine.equalsIgnoreCase(demande.codeOrigine())) continue;
            if (!demande.codeDestination().isBlank() && !destination.equalsIgnoreCase(demande.codeDestination())) continue;
            if (demande.date() != null && !v.depart.toLocalDate().equals(demande.date())) continue;
            BaseTemporaire.Section s = base.section(v, demande.typeSection());
            if (s == null) continue;
            BaseTemporaire.Exploitant e = base.exploitants.get(v.exploitant);
            double prix = (e == null ? 0 : e.pleinTarif) * s.pourcentage;
            int libres = s.places - base.reservees(v, s.type, t);
            int duree = (int) Duration.between(v.depart, v.arrivee).toMinutes();
            res.add(new DetailsVoyage(v.numero, origine, destination, v.depart, v.arrivee, libres, prix,
                    e == null ? v.exploitant : e.nom, duree));
        }
        return res;
    }
}
