package domaine.vehicules;

/**
 * Disposition des sièges d'une rangée. Le plan donne les colonnes et les allées (_) :
 * une place à côté d'un _ est côté allée, la première et la dernière sont côté fenêtre.
 * AUCUNE sert aux sections de paquebot (cabines).
 */
public enum Disposition {
    ETROIT("S", "A_BC"), CONFORT("C", "AB_CD"), MOYEN("M", "ABC_DEF"), LARGE("L", "ABC_DEFG_HIJ"), AUCUNE("", "");

    private final String code;
    private final String plan;

    Disposition(String code, String plan) {
        this.code = code;
        this.plan = plan;
    }

    public String getCode() { return code; }

    /** Lettres des colonnes, dans l'ordre. */
    public String getColonnes() { return plan.replace("_", ""); }

    public boolean estFenetre(char colonne) {
        String c = getColonnes();
        return !c.isEmpty() && (colonne == c.charAt(0) || colonne == c.charAt(c.length() - 1));
    }

    public boolean estAllee(char colonne) {
        int i = plan.indexOf(colonne);
        return i >= 0 && ((i > 0 && plan.charAt(i - 1) == '_') || (i < plan.length() - 1 && plan.charAt(i + 1) == '_'));
    }
}
