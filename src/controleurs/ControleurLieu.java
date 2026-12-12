package controleurs;

import controleurs.fabriques.AbstractFactory;
import domaine.localisation.LieuTransport;
import domaine.localisation.RegistreLieux;
import domaine.localisation.TypeLieu;
import domaine.voyages.CatalogueVoyages;

import java.util.List;

public class ControleurLieu {

    private final Systeme systeme;
    private final RegistreLieux lieux;
    private final CatalogueVoyages catalogue;

    public ControleurLieu(Systeme systeme) {
        this.systeme = systeme;
        this.lieux = systeme.getLieux();
        this.catalogue = systeme.getVoyages();
    }

    public LieuTransport creerLieu(TypeLieu type, InfosLieu infos) {
        valider(infos);
        LieuTransport l = AbstractFactory.pour(type).createLieuTransport(infos);
        lieux.ajouter(l);
        systeme.notifierChangement();
        return l;
    }

    public void modifierLieu(TypeLieu type, String code, InfosLieu nouvellesInformations) {
        LieuTransport l = trouver(type, code);
        String nouveauCode = nouvellesInformations.code();
        valider(nouvellesInformations);
        if (!code.equalsIgnoreCase(nouveauCode) && lieux.contient(nouveauCode)) {
            throw new IllegalArgumentException("Le code " + nouveauCode + " existe déjà.");
        }
        lieux.retirer(code);
        l.setCode(nouveauCode);
        l.setVille(nouvellesInformations.ville());
        lieux.ajouter(l);
        systeme.notifierChangement();
    }

    public void supprimerLieu(TypeLieu type, String code) {
        LieuTransport l = trouver(type, code);
        if (!catalogue.selectionnerParLieu(l).isEmpty()) {
            throw new IllegalArgumentException("Le lieu " + code + " est utilisé par un voyage.");
        }
        lieux.retirer(code);
        systeme.notifierChangement();
    }

    public InfosLieu rechercherLieu(TypeLieu type, String code) {
        LieuTransport l = trouver(type, code);
        return new InfosLieu(l.getCode(), l.getVille());
    }

    public List<LieuTransport> listerLieux() {
        return lieux.tous();
    }

    LieuTransport trouver(TypeLieu type, String code) {
        LieuTransport l = lieux.trouver(code);
        if (l == null || l.getType() != type) throw new IllegalArgumentException("Lieu introuvable : " + type + " " + code);
        return l;
    }

    private static void valider(InfosLieu infos) {
        if (infos.code() == null || !infos.code().matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Le code d'un lieu a exactement 3 lettres majuscules.");
        }
        if (infos.ville() == null || infos.ville().isBlank()) throw new IllegalArgumentException("La ville est obligatoire.");
    }
}
