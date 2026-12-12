package domaine.voyages;

import domaine.localisation.Port;

/** Escale d'un itinéraire dans un port, à une position donnée. */
public record EscalePortuaire(Port port, int ordre) { }
