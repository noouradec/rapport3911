package controleurs;

import domaine.voyages.TypeVoyage;

import java.time.LocalDate;

/** Critères de recherche du client. C'est le créateur du patron Memento. */
public class InfosRecherche {

    private EtatRecherche state;

    public InfosRecherche(TypeVoyage typeVoyage, String codeOrigine, String codeDestination,
                          LocalDate date, String typeSection) {
        state = new EtatRecherche(typeVoyage, codeOrigine, codeDestination, date, typeSection);
    }

    public TypeVoyage typeVoyage() { return state.typeVoyage(); }
    public String codeOrigine() { return state.codeOrigine(); }
    public String codeDestination() { return state.codeDestination(); }
    public LocalDate date() { return state.date(); }
    public String typeSection() { return state.typeSection(); }

    /** Sauvegarde les critères actuels. */
    public Memento establish() {
        return new Memento(state);
    }

    /** Remet les critères d'une sauvegarde. */
    public void restore(Memento m) {
        state = m.getState();
    }
}
