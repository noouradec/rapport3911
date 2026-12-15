package controleurs;

import java.time.LocalDateTime;

/** Un resultat de recherche, pret a afficher. */
public record DetailsVoyage(String numero, String origine, String destination,
                            LocalDateTime dateHeureDepart, LocalDateTime dateHeureArrivee,
                            int placesDisponibles, double prix, String exploitant, int duree) { }
