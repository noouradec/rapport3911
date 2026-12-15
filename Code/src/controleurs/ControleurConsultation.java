package controleurs;

import domaine.exploitants.Exploitant;
import domaine.exploitants.RegistreExploitants;
import domaine.exploitants.TypeExploitant;
import domaine.localisation.LieuTransport;
import domaine.localisation.RegistreLieux;
import domaine.localisation.TypeLieu;
import domaine.voyages.CatalogueVoyages;
import domaine.voyages.Voyage;

import java.util.List;

/** Consultation des voyages par l'administrateur. La vue les affiche avec VisiteurAdmin. */
public class ControleurConsultation {

    private final CatalogueVoyages catalogue;
    private final RegistreLieux lieux;
    private final RegistreExploitants exploitants;

    public ControleurConsultation(Systeme systeme) {
        this.catalogue = systeme.getVoyages();
        this.lieux = systeme.getLieux();
        this.exploitants = systeme.getExploitants();
    }

    public List<Voyage> consulterVoyagesParLieu(TypeLieu typeLieu, String codeLieu) {
        LieuTransport l = lieux.trouver(codeLieu);
        if (l == null || l.getType() != typeLieu) throw new IllegalArgumentException("Lieu introuvable : " + typeLieu + " " + codeLieu);
        return catalogue.selectionnerParLieu(l);
    }

    public List<Voyage> consulterVoyagesParExploitant(TypeExploitant typeExploitant, String codeExploitant) {
        Exploitant e = exploitants.trouver(codeExploitant);
        if (e == null || e.getType() != typeExploitant) {
            throw new IllegalArgumentException("Exploitant introuvable : " + typeExploitant + " " + codeExploitant);
        }
        return catalogue.selectionnerParExploitant(e);
    }
}
