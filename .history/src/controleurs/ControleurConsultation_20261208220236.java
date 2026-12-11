package controleurs;

import domaine.exploitants.TypeExploitant;
import domaine.localisation.TypeLieu;
import temporaire.BaseTemporaire;

import java.util.ArrayList;
import java.util.List;

/**
 * TEMPORAIRE. Dans le design, ces operations retournent des List<Voyage>
 * que la vue affiche avec VisiteurAdmin. Ici, elles retournent deja les lignes.
 */
public class ControleurConsultation {

    private final BaseTemporaire base = BaseTemporaire.get();

    public List<String> consulterVoyagesParLieu(TypeLieu typeLieu, String codeLieu) {
        BaseTemporaire.Lieu l = base.lieux.get(codeLieu);
        if (l == null || l.type != typeLieu) throw new IllegalArgumentException("Lieu introuvable : " + typeLieu + " " + codeLieu);
        List<String> res = new ArrayList<>();
        for (BaseTemporaire.Voyage v : base.voyages.values()) {
            if (v.lieux.contains(codeLieu)) res.add(base.ligneAdmin(v));
        }
        return res;
    }

    public List<String> consulterVoyagesParExploitant(TypeExploitant typeExploitant, String codeExploitant) {
        BaseTemporaire.Exploitant e = base.exploitants.get(codeExploitant);
        if (e == null || e.type != typeExploitant) throw new IllegalArgumentException("Exploitant introuvable : " + typeExploitant + " " + codeExploitant);
        List<String> res = new ArrayList<>();
        for (BaseTemporaire.Voyage v : base.voyages.values()) {
            if (v.exploitant.equals(codeExploitant)) res.add(base.ligneAdmin(v));
        }
        return res;
    }
}
