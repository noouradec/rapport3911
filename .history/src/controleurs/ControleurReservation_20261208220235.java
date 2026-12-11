package controleurs;

import domaine.reservations.Priorite;
import temporaire.BaseTemporaire;

import java.time.LocalDateTime;

/** TEMPORAIRE : signature du design, corps a remplacer (ServiceDisponibilite, strategies, RegistreReservations). */
public class ControleurReservation {

    private final BaseTemporaire base = BaseTemporaire.get();

    public DetailsReservation reserver(String numeroVoyage, String typeSection, Priorite preference) {
        LocalDateTime t = LocalDateTime.now();
        BaseTemporaire.Voyage v = base.voyages.get(numeroVoyage);
        if (v == null) throw new IllegalArgumentException("Voyage introuvable : " + numeroVoyage);
        BaseTemporaire.Section s = base.section(v, typeSection);
        if (s == null) throw new IllegalArgumentException("Ce voyage n'a pas de section " + typeSection + ".");
        int prises = base.reservees(v, s.type, t);
        if (prises >= s.places) throw new IllegalArgumentException("Aucune place disponible dans la section " + s.type + ".");
        String place = s.capacite > 0 ? "Cabine " + (prises + 1)
                : s.type + (prises / 6 + 1) + "ABCDEF".charAt(preference == Priorite.FENETRE ? 0 : preference == Priorite.AILE ? 2 : prises % 6);
        BaseTemporaire.Exploitant e = base.exploitants.get(v.exploitant);
        double prix = (e == null ? 0 : e.pleinTarif) * s.pourcentage;
        BaseTemporaire.Reservation r = base.creerReservation(v.numero, s.type, place, prix, t.plusHours(24));
        base.changement();   // une reservation doit aussi notifier (exemple du bonus)
        return new DetailsReservation(r.numero, v.numero, place, prix, r.echeance);
    }
}
