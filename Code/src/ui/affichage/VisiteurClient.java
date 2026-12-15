package ui.affichage;

import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Section;
import domaine.vehicules.TypeSection;
import domaine.voyages.Itineraire;
import domaine.voyages.Trajet;
import domaine.voyages.Vol;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;

/**
 * Disponibilités vues par le client pour une classe donnée :
 * YUL-YYZ:[AIRC]AC101(2026.12.20:08:00-2026.12.20:09:15)|200.00|E117
 * Un voyage sans place libre dans cette classe n'est pas affiché.
 */
public class VisiteurClient extends VisiteurAffichage {

    private final char codeSection;

    public VisiteurClient(char codeSection, ServiceDisponibilite disponibilite, LocalDateTime t) {
        super(disponibilite, t);
        this.codeSection = codeSection;
    }

    @Override public void visiterVol(Vol v) { afficherDisponibilite(lieux(v), v); }
    @Override public void visiterTrajet(Trajet t) { afficherDisponibilite(lieux(t), t); }
    @Override public void visiterItineraire(Itineraire i) { afficherDisponibilite(lieux(i), i); }

    private void afficherDisponibilite(String lieux, Voyage v) {
        TypeSection type = v.trouverTypeSection(String.valueOf(codeSection));
        if (type == null) return;
        Section s = v.getVehicule().getSection(type);
        int libres = placesLibres(v, s);
        if (libres > 0) {
            ajouterLigne(entete(lieux, v) + "|" + prix(s.getPrix()) + "|" + codeSection + libres);
        }
    }
}
