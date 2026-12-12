package controleurs;

/** Memento (patron Memento) : sauvegarde des critères d'une recherche. Seul InfosRecherche lit son contenu. */
public class Memento {

    private EtatRecherche state;

    Memento(EtatRecherche state) {
        this.state = state;
    }

    EtatRecherche getState() { return state; }

    void setState(EtatRecherche s) { this.state = s; }
}
