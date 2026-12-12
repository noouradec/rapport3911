package domaine.vehicules;

import generique.registres.Registre;

public class RegistreVehicules extends Registre<Vehicule> {
    @Override
    protected String cle(Vehicule v) { return v.getCode(); }
}
