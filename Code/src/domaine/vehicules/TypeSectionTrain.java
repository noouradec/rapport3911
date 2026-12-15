package domaine.vehicules;

public enum TypeSectionTrain implements TypeSection {
    PREMIERE('P', "Première"), ECONOMIQUE('E', "Économique");

    private final char code;
    private final String nom;

    TypeSectionTrain(char code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    @Override public char getCode() { return code; }
    @Override public String getNom() { return nom; }
}
