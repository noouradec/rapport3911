package domaine.localisation;

public class Aeroport extends LieuTransport {

    public Aeroport(String code, String ville) {
        super(code, ville);
    }

    @Override
    public TypeLieu getType() { return TypeLieu.AEROPORT; }
}
