package domaine.vehicules;

public enum TypeSectionPaquebot implements TypeSection {
    SUITE('S', "Suite"), FAMILLE_DELUXE('D', "Famille deluxe"), FAMILLE('F', "Famille"), VUE_OCEAN('O', "Vue sur l'océan"), INTERIEURE('I', "Intérieure");

    private final char code;
    private final String nom;

    TypeSectionPaquebot(char code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    @Override public char getCode() { return code; }
    @Override public String getNom() { return nom; }
}
