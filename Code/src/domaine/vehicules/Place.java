package domaine.vehicules;

/** Siège ou cabine qu'on peut réserver. */
public abstract class Place {

    public abstract Section getSection();

    /** Identifiant affiché au client (ex. 12A ou Cabine 3). */
    public abstract String getCode();

    public abstract boolean correspondA(Priorite preference);

    public double getPrix() {
        return getSection().getPrix();
    }

    @Override
    public String toString() { return getCode(); }
}
