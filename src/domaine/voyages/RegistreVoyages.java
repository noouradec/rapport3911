package domaine.voyages;

import domaine.exploitants.Exploitant;
import domaine.localisation.LieuTransport;
import generique.registres.Registre;

import java.util.List;

public class RegistreVoyages extends Registre<Voyage> implements CatalogueVoyages {

    @Override
    protected String cle(Voyage v) { return v.getNumero(); }

    @Override
    public List<Voyage> selectionnerParExploitant(Exploitant e) {
        return selectionner(v -> v.getExploitant() == e);
    }

    @Override
    public List<Voyage> selectionnerParLieu(LieuTransport l) {
        return selectionner(v -> v.passePar(l));
    }

    @Override
    public void accepter(Visiteur visiteur) {
        for (Voyage v : tous()) v.accepter(visiteur);
    }
}
