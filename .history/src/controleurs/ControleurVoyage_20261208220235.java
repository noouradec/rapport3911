package controleurs;

import domaine.voyages.TypeVoyage;
import temporaire.BaseTemporaire;

/**
 * TEMPORAIRE : signatures du design, corps a remplacer par le vrai code
 * (fabriques, RegistreVoyages). Ecart avec le diagramme : rechercherVoyage
 * retourne ici un InfosVoyage (et non un Voyage), ce qui permet a la commande
 * de suppression de recreer le voyage a l'annulation sans connaitre le domaine.
 */
public class ControleurVoyage {

    private final BaseTemporaire base = BaseTemporaire.get();

    public void creerVoyage(TypeVoyage type, InfosVoyage infos) {
        valider(infos);
        if (base.voyages.containsKey(infos.numero())) throw new IllegalArgumentException("Le numero " + infos.numero() + " existe deja.");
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
            throw new IllegalArgumentException("Le numero " + nouvellesInformations.numero() + " existe deja.");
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
        if (i.numero().isBlank()) throw new IllegalArgumentException("Le numero est obligatoire.");
        if (!base.exploitants.containsKey(i.codeExploitant())) throw new IllegalArgumentException("Exploitant introuvable : " + i.codeExploitant());
        if (!base.vehicules.containsKey(i.codeVehicule())) throw new IllegalArgumentException("Vehicule introuvable : " + i.codeVehicule());
        if (i.codesLieux().size() < 2) throw new IllegalArgumentException("Il faut au moins une origine et une destination.");
        for (String c : i.codesLieux()) {
            if (!base.lieux.containsKey(c)) throw new IllegalArgumentException("Lieu introuvable : " + c);
        }
        if (!i.dateHeureArrivee().isAfter(i.dateHeureDepart())) throw new IllegalArgumentException("L'arrivee doit suivre le depart.");
    }
}
