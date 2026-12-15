package domaine.localisation;

/** Lieu de départ ou d'arrivée d'un voyage : aéroport, gare ou port. */
public abstract class LieuTransport {

    private String code;
    private String ville;

    protected LieuTransport(String code, String ville) {
        this.code = code;
        this.ville = ville;
    }

    public String getCode() { return code; }
    public String getVille() { return ville; }

    public void setCode(String code) { this.code = code; }
    public void setVille(String ville) { this.ville = ville; }

    public abstract TypeLieu getType();
}
