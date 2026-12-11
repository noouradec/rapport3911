package controleurs;

import domaine.localisation.TypeLieu;
import temporaire.BaseTemporaire;

/**
 * TEMPORAIRE : signatures du design, corps a remplacer par le vrai code
 * (CreateurLieux / fabriques, RegistreLieux). Dans le design, creerLieu
 * retourne un LieuTransport.
 */
public class ControleurLieu {

    private final BaseTemporaire base = BaseTemporaire.get();

    public void creerLieu(TypeLieu type, InfosLieu infos) {
        if (infos.code().isBlank()) throw new IllegalArgumentException("Le code est obligatoire.");
        if (base.lieux.containsKey(infos.code())) throw new IllegalArgumentException("Le code " + infos.code() + " existe deja.");
        base.creerLieu(type, infos.code(), infos.ville());
        base.changement();
    }

    public void modifierLieu(TypeLieu type, String code, InfosLieu nouvellesInformations) {
        BaseTemporaire.Lieu l = trouver(type, code);
        if (!code.equals(nouvellesInformations.code())) {
            if (base.lieux.containsKey(nouvellesInformations.code())) throw new IllegalArgumentException("Le code " + nouvellesInformations.code() + " existe deja.");
            base.lieux.remove(code);
            l.code = nouvellesInformations.code();
            base.lieux.put(l.code, l);
        }
        l.ville = nouvellesInformations.ville();
        base.changement();
    }

    public void supprimerLieu(TypeLieu type, String code) {
        trouver(type, code);
        base.lieux.remove(code);
        base.changement();
    }

    public InfosLieu rechercherLieu(TypeLieu type, String code) {
        BaseTemporaire.Lieu l = trouver(type, code);
        return new InfosLieu(l.code, l.ville);
    }

    private BaseTemporaire.Lieu trouver(TypeLieu type, String code) {
        BaseTemporaire.Lieu l = base.lieux.get(code);
        if (l == null || l.type != type) throw new IllegalArgumentException("Lieu introuvable : " + type + " " + code);
        return l;
    }
}
