package controleurs;

import java.time.LocalDateTime;

/** Confirmation d'une reservation, avant paiement. */
public record DetailsReservation(String numeroReservation, String numeroVoyage, String place,
                                 double prix, LocalDateTime echeance) { }
