package domaine.voyages;

import domaine.exploitants.Exploitant;
import domaine.localisation.LieuTransport;
import generique.registres.Specification;

import java.util.List;

/** Ensemble des voyages offerts. C'est l'état du sujet DatabaseSystemVoyage. */
public interface CatalogueVoyages {
    Voyage trouver(String numero);
    List<Voyage> tous();
    List<Voyage> selectionner(Specification<? super Voyage> critere);
    List<Voyage> selectionnerParExploitant(Exploitant e);
    List<Voyage> selectionnerParLieu(LieuTransport l);

    /** Passe le visiteur à chaque voyage (structure d'objets du patron Visiteur). */
    void accepter(Visiteur v);
}
