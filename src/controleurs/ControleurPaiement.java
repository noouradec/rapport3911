package controleurs;

import temporaire.BaseTemporaire;

import java.time.LocalDateTime;

//fake
public class ControleurPaiement {

    private final BaseTemporaire base = BaseTemporaire.get();

    public RecuPaiement payer(InfosPaiement demande) {
        BaseTemporaire.Reservation r = base.reservations.get(demande.numeroReservation().trim());
        if (r == null) throw new IllegalArgumentException("Réservation introuvable.");
        if (r.payee) throw new IllegalArgumentException("Cette réservation est déjà payée.");
        if (!r.estActive(LocalDateTime.now())) throw new IllegalArgumentException("Cette réservation est expirée.");
        if (demande.noms().isBlank() || demande.numeroPasseport().isBlank()) throw new IllegalArgumentException("Le nom et le passeport sont obligatoires.");
        if (demande.carte().replace(" ", "").length() < 12) throw new IllegalArgumentException("Numéro de carte invalide.");
        r.payee = true;
        base.changement();
        return new RecuPaiement(r.numero, r.prix, base.nouveauNumero("C"));
    }
}
