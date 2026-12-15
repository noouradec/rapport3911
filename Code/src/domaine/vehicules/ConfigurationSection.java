package domaine.vehicules;

/** Description d'une section à créer dans un véhicule. capaciteMaxParCabine vaut 0 pour des sièges. */
public record ConfigurationSection(char codeType, Disposition disposition, int nombrePlaces,
                                   double pourcentagePleinTarif, int capaciteMaxParCabine) {
    public ConfigurationSection {
        if (nombrePlaces <= 0) throw new IllegalArgumentException("Le nombre de places doit être positif.");
        if (pourcentagePleinTarif <= 0 || pourcentagePleinTarif > 1) {
            throw new IllegalArgumentException("Le pourcentage du plein tarif doit être entre 1 et 100.");
        }
    }
}
