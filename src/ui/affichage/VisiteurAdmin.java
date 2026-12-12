package ui.affichage;

import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Section;
import domaine.voyages.Itineraire;
import domaine.voyages.Trajet;
import domaine.voyages.Vol;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;

/**
 * Consultation de l'administrateur, une ligne par voyage avec le détail de chaque section :
 * YUL-YYZ:[AIRC]AC101(2026.12.20:08:00-2026.12.20:09:15)|FS(0/12)400.00|EL(3/120)200.00
 */
public class VisiteurAdmin extends VisiteurAffichage {

    public VisiteurAdmin(ServiceDisponibilite disponibilite, LocalDateTime t) {
        super(disponibilite, t);
    }

    @Override public void visiterVol(Vol v) { ajouterLigne(entete(lieux(v), v) + sections(v)); }
    @Override public void visiterTrajet(Trajet t) { ajouterLigne(entete(lieux(t), t) + sections(t)); }
    @Override public void visiterItineraire(Itineraire i) { ajouterLigne(entete(lieux(i), i) + sections(i)); }

    private String sections(Voyage v) {
        StringBuilder sb = new StringBuilder();
        for (Section s : v.getSections()) {
            int total = s.getNombrePlaces();
            int reservees = total - placesLibres(v, s);
            sb.append('|').append(s.getType().getCode()).append(s.getDisposition().getCode()).append('(')
              .append(reservees).append('/').append(total).append(')').append(prix(s.getPrix()));
        }
        return sb.toString();
    }
}
