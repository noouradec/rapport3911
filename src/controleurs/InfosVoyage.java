package controleurs;

import java.time.LocalDateTime;
import java.util.List;

/** Donnees saisies pour un voyage**/
public record InfosVoyage(String numero, String codeExploitant, String codeVehicule,
                          List<String> codesLieux, LocalDateTime dateHeureDepart,
                          LocalDateTime dateHeureArrivee) { }
