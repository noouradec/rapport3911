package domaine.localisation;

import generique.registres.Registre;

public class RegistreLieux extends Registre<LieuTransport> {
    @Override
    protected String cle(LieuTransport l) { return l.getCode(); }
}
