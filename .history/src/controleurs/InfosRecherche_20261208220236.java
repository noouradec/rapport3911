package controleurs;

import domaine.voyages.TypeVoyage;

import java.time.LocalDate;

/** Criteres de recherche du client. date peut etre null (toutes les dates). */
public record InfosRecherche(TypeVoyage typeVoyage, String codeOrigine, String codeDestination,
                             LocalDate date, String typeSection) { }
