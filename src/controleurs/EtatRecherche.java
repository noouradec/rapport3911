package controleurs;

import domaine.voyages.TypeVoyage;

import java.time.LocalDate;

/** Critères d'une recherche, tels que sauvegardés dans un Memento. */
public record EtatRecherche(TypeVoyage typeVoyage, String codeOrigine, String codeDestination,
                            LocalDate date, String typeSection) { }
