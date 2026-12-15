package domaine.localisation;

public class Gare extends LieuTransport {

    public Gare(String code, String ville) {
        super(code, ville);
    }

    @Override
    public TypeLieu getType() { return TypeLieu.GARE; }
}
