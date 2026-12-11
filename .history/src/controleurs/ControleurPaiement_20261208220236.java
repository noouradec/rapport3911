package controleurs;

import temporaire.BaseTemporaire;

import java.time.LocalDateTime;

/** TEMPORAIRE : signature du design, corps a remplacer (ServicePaiement, ProcesseurPaiement). */
public class ControleurPaiement {

    private final BaseTemporaire base = BaseTemporaire.get();

    public RecuPaiement payer(InfosPaiement demande) {
        BaseTemporaire.Reservation r = base.reservations.get(demande.numeroReservation().trim());
        if (r == null) throw new IllegalArgumentException("Reservation introuvable.");
        if (r.payee) throw new IllegalArgumentException("Cette reservation est deja payee.");
        if (!r.estActive(LocalDateTime.now())) throw new IllegalArgumentException("Cette reservation est expiree.");
        if (demande.noms().isBlank() || demande.numeroPasseport().isBlank()) throw new IllegalArgumentException("Le nom et le passeport sont obligatoires.");
        if (demande.carte().replace(" ", "").length() < 12) throw new IllegalArgumentException("Numero de carte invalide.");
        r.payee = true;
        base.changement();
        return new RecuPaiement(r.numero, r.prix, base.nouveauNumero("C"));
    }
}
