package controleurs;

/** Recu remis apres un paiement accepte. */
public record RecuPaiement(String numeroReservation, double montant, String numeroConfirmation) { }
