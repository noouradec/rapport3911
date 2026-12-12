package controleurs;

import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Section;
import domaine.vehicules.TypeSection;
import domaine.voyages.CatalogueVoyages;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Recherche de voyages par le client. C'est aussi le gardien (caretaker) du patron Memento :
 * il garde les recherches précédentes sans jamais lire leur contenu.
 */
public class ControleurRecherche {

    private final CatalogueVoyages catalogue;
    private final CreateurFiltresVoyages createurFiltres = new CreateurFiltresVoyages();
    private final ServiceDisponibilite disponibilite;
    private final Deque<Memento> listeMementos = new ArrayDeque<>();

    public ControleurRecherche(Systeme systeme) {
        this.catalogue = systeme.getVoyages();
        this.disponibilite = new ServiceDisponibilite(systeme.getReservations());
    }

    /** Voyages qui correspondent aux critères et qui ont encore au moins une place dans la section. */
    public List<DetailsVoyage> rechercher(InfosRecherche demande) {
        LocalDateTime t = maintenant();
        List<DetailsVoyage> res = new ArrayList<>();
        for (Voyage v : catalogue.selectionner(createurFiltres.creer(demande))) {
            TypeSection type = v.trouverTypeSection(demande.typeSection());
            Section s = v.getVehicule().getSection(type);
            int libres = disponibilite.getPlacesDisponibles(v, type, t).size();
            if (libres > 0) {
                res.add(new DetailsVoyage(v.getNumero(), v.getOrigine().getCode(), v.getDestination().getCode(),
                        v.getDateHeureDepart(), v.getDateHeureArrivee(), libres, s.getPrix(),
                        v.getExploitant().getNom(), v.getDuree()));
            }
        }
        return res;
    }

    public void add(Memento m) {
        listeMementos.push(m);
    }

    /** Dernière recherche sauvegardée, ou null s'il n'y en a plus. */
    public Memento get() {
        return listeMementos.poll();
    }

    public boolean aDesRecherchesPrecedentes() {
        return !listeMementos.isEmpty();
    }

    public LocalDateTime maintenant() {
        return LocalDateTime.now();
    }
}
