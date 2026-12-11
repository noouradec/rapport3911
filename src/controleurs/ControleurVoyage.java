package controleurs;

import domaine.voyages.TypeVoyage;
import temporaire.BaseTemporaire;

public class ControleurVoyage {

    private final BaseTemporaire base = BaseTemporaire.get();

    public void creerVoyage(TypeVoyage type, InfosVoyage infos) {
        valider(infos);
        if (base.voyages.containsKey(infos.numero())) throw new IllegalArgumentException("Le numéro " + infos.numero() + " existe déjà.");
        base.creerVoyage(type, infos.numero(), infos.codeExploitant(), infos.codeVehicule(), infos.codesLieux(),
                infos.dateHeureDepart(), infos.dateHeureArrivee());
        base.changement();
    }

    public InfosVoyage rechercherVoyage(TypeVoyage type, String identifiantVoyage) {
        BaseTemporaire.Voyage v = trouver(type, identifiantVoyage);
        return new InfosVoyage(v.numero, v.exploitant, v.vehicule, v.lieux, v.depart, v.arrivee);
    }

    public void modifierVoyage(TypeVoyage type, InfosVoyage nouvellesInformations, String identifiantVoyage) {
        trouver(type, identifiantVoyage);
        valider(nouvellesInformations);
        if (!identifiantVoyage.equals(nouvellesInformations.numero()) && base.voyages.containsKey(nouvellesInformations.numero())) {
            throw new IllegalArgumentException("Le numéro " + nouvellesInformations.numero() + " existe déjà.");
        }
        base.voyages.remove(identifiantVoyage);
        base.creerVoyage(type, nouvellesInformations.numero(), nouvellesInformations.codeExploitant(),
                nouvellesInformations.codeVehicule(), nouvellesInformations.codesLieux(),
                nouvellesInformations.dateHeureDepart(), nouvellesInformations.dateHeureArrivee());
        base.changement();
    }

    public void supprimerVoyage(TypeVoyage type, String identifiantVoyage) {
        trouver(type, identifiantVoyage);
        base.voyages.remove(identifiantVoyage);
        base.changement();
    }

    private BaseTemporaire.Voyage trouver(TypeVoyage type, String id) {
        BaseTemporaire.Voyage v = base.voyages.get(id);
        if (v == null || v.type != type) throw new IllegalArgumentException("Voyage introuvable : " + type + " " + id);
        return v;
    }

    private void valider(InfosVoyage i) {
        if (i.numero().isBlank()) throw new IllegalArgumentException("Le numéro est obligatoire.");
        if (!base.exploitants.containsKey(i.codeExploitant())) throw new IllegalArgumentException("Exploitant introuvable : " + i.codeExploitant());
        if (!base.vehicules.containsKey(i.codeVehicule())) throw new IllegalArgumentException("Véhicule introuvable : " + i.codeVehicule());
        if (i.codesLieux().size() < 2) throw new IllegalArgumentException("Il faut au moins une origine et une destination.");
        for (String c : i.codesLieux()) {
            if (!base.lieux.containsKey(c)) throw new IllegalArgumentException("Lieu introuvable : " + c);
        }
        if (!i.dateHeureArrivee().isAfter(i.dateHeureDepart())) throw new IllegalArgumentException("L'arrivée doit suivre le départ.");
    }
}
