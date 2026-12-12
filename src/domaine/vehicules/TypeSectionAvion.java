package domaine.vehicules;

public enum TypeSectionAvion implements TypeSection {
    PREMIERE('F', "Première"), AFFAIRES('A', "Affaires"), ECONOMIQUE_PREMIUM('P', "Économique premium"), ECONOMIQUE('E', "Économique");

    private final char code;
    private final String nom;

    TypeSectionAvion(char code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    @Override public char getCode() { return code; }
    @Override public String getNom() { return nom; }
}
