package domaine.vehicules;

/** Classe d'une section (première, économique, suite...). Chaque genre de véhicule a ses propres types. */
public interface TypeSection {
    char getCode();
    String getNom();
}
