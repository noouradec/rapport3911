package controleurs;

/** Configuration d'une section d'un vehicule. capaciteMaxParCabine vaut 0 pour les sieges. */
public record InfosSection(String typeSection, String disposition, int nombrePlaces,
                           double pourcentagePleinTarif, int capaciteMaxParCabine) { }
