package domaine.localisation;

public class Port extends LieuTransport {

    public Port(String code, String ville) {
        super(code, ville);
    }

    @Override
    public TypeLieu getType() { return TypeLieu.PORT; }
}
