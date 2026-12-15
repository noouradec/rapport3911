package domaine.voyages;

import generique.observation.DatabaseSystem;

/**
 * Sujet concret (patron Observateur). Son état est le catalogue des voyages :
 * setState() est appelé après chaque modification et prévient les vues,
 * qui relisent l'état avec getState() (variante pull).
 */
public class DatabaseSystemVoyage extends DatabaseSystem {

    private CatalogueVoyages state;

    public DatabaseSystemVoyage(CatalogueVoyages catalogue) {
        this.state = catalogue;
    }

    public CatalogueVoyages getState() {
        return state;
    }

    public void setState(CatalogueVoyages state) {
        this.state = state;
        notifyObservers();
    }
}
