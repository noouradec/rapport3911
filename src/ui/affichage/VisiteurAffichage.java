package ui.affichage;

import domaine.localisation.LieuTransport;
import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Section;
import domaine.voyages.Itineraire;
import domaine.voyages.Trajet;
import domaine.voyages.Visiteur;
import domaine.voyages.Vol;
import domaine.voyages.Voyage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Partie commune aux visiteurs d'affichage : les lignes produites et l'en-tête d'un voyage. */
public abstract class VisiteurAffichage implements Visiteur {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy.MM.dd:HH:mm");

    private final List<String> lignes = new ArrayList<>();
    private final ServiceDisponibilite disponibilite;
    private final LocalDateTime t;

    protected VisiteurAffichage(ServiceDisponibilite disponibilite, LocalDateTime t) {
        this.disponibilite = disponibilite;
        this.t = t;
    }

    public List<String> getLignes() { return lignes; }

    protected void ajouterLigne(String ligne) { lignes.add(ligne); }

    /** Ex. YUL-YYZ:[AIRCAN]AC0481(2026.11.28:06:00-2026.11.28:07:24) */
    protected String entete(String lieux, Voyage v) {
        return lieux + ":[" + v.getExploitant().getCode() + "]" + v.getNumero() + "("
                + v.getDateHeureDepart().format(DATE) + "-" + v.getDateHeureArrivee().format(DATE) + ")";
    }

    protected String lieux(Vol v) { return v.getOrigine().getCode() + "-" + v.getDestination().getCode(); }
    protected String lieux(Trajet t) { return joindre(t.getLieux()); }
    protected String lieux(Itineraire i) { return joindre(i.getLieux()); }

    protected int placesLibres(Voyage v, Section s) {
        return disponibilite.getPlacesDisponibles(v, s.getType(), t).size();
    }

    protected static String prix(double p) { return String.format(Locale.ROOT, "%.2f", p); }

    private static String joindre(List<? extends LieuTransport> lieux) {
        StringBuilder sb = new StringBuilder();
        for (LieuTransport l : lieux) {
            if (sb.length() > 0) sb.append('-');
            sb.append(l.getCode());
        }
        return sb.toString();
    }
}
