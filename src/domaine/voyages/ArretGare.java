package domaine.voyages;

import domaine.localisation.Gare;

/** Arrêt d'un trajet dans une gare, à une position donnée. */
public record ArretGare(Gare gare, int ordre) { }
