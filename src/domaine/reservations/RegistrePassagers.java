package domaine.reservations;

import generique.registres.Registre;

public class RegistrePassagers extends Registre<Passager> {

    @Override
    protected String cle(Passager p) { return p.getNumeroPasseport(); }

    public Passager trouverParPasseport(String numeroPasseport) {
        return trouver(numeroPasseport);
    }
}
