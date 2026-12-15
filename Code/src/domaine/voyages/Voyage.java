package domaine.voyages;

import domaine.exploitants.Exploitant;
import domaine.localisation.LieuTransport;
import domaine.vehicules.Place;
import domaine.vehicules.Section;
import domaine.vehicules.TypeSection;
import domaine.vehicules.Vehicule;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Vol, trajet en train ou itinéraire de croisière. */
public abstract class Voyage implements IVisitable {

    private final String numero;
    private final LocalDateTime dateHeureDepart;
    private final LocalDateTime dateHeureArrivee;

    protected Voyage(String numero, LocalDateTime dateHeureDepart, LocalDateTime dateHeureArrivee) {
        if (numero == null || numero.isBlank()) throw new IllegalArgumentException("Le numéro est obligatoire.");
        if (dateHeureDepart == null || dateHeureArrivee == null || !dateHeureArrivee.isAfter(dateHeureDepart)) {
            throw new IllegalArgumentException("L'arrivée doit suivre le départ.");
        }
        this.numero = numero;
        this.dateHeureDepart = dateHeureDepart;
        this.dateHeureArrivee = dateHeureArrivee;
    }

    public String getNumero() { return numero; }
    public LocalDateTime getDateHeureDepart() { return dateHeureDepart; }
    public LocalDateTime getDateHeureArrivee() { return dateHeureArrivee; }

    /** Durée en minutes. */
    public int getDuree() {
        return (int) Duration.between(dateHeureDepart, dateHeureArrivee).toMinutes();
    }

    public abstract Vehicule getVehicule();
    public abstract Exploitant getExploitant();
    public abstract TypeVoyage getType();

    /** Lieux visités, dans l'ordre (origine en premier, destination en dernier). */
    public abstract List<? extends LieuTransport> getLieux();

    public LieuTransport getOrigine() { return getLieux().get(0); }
    public LieuTransport getDestination() { return getLieux().get(getLieux().size() - 1); }

    public boolean passePar(LieuTransport l) {
        return getLieux().contains(l);
    }

    public TypeSection trouverTypeSection(String nom) {
        TypeSection t = getVehicule().trouverTypeSection(nom);
        return t != null && getVehicule().getSection(t) != null ? t : null;
    }

    public List<Section> getSections() {
        return getVehicule().getSections();
    }

    public List<Place> getPlaces(TypeSection type) {
        Section s = getVehicule().getSection(type);
        return s == null ? List.of() : s.getPlaces();
    }
}
