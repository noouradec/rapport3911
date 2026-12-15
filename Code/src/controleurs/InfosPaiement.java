package controleurs;

/** Donnees du passager et de la carte, saisies au paiement. */
public record InfosPaiement(String numeroReservation, String noms, String courriel,
                            String numeroPasseport, String carte) { }
