package domaine.vehicules;

import domaine.exploitants.Exploitant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Avion, train ou paquebot. Ses sections sont configurées par l'administrateur. */
public abstract class Vehicule {

    private final String code;
    private Exploitant exploitant;
    private final List<Section> sections = new ArrayList<>();
    protected final PolitiqueTarif politique = new TarificationCompagnie();

    protected Vehicule(String code) {
        this.code = code;
    }

    public String getCode() { return code; }
    public Exploitant getExploitant() { return exploitant; }

    /** Le véhicule appartient à l'exploitant du premier voyage qui l'utilise. */
    public void setExploitant(Exploitant exploitant) { this.exploitant = exploitant; }

    public List<Section> getSections() { return Collections.unmodifiableList(sections); }

    public Section getSection(TypeSection type) {
        for (Section s : sections) if (s.getType() == type) return s;
        return null;
    }

    public abstract GenreVehicule getGenre();

    /** Types de section permis pour ce genre de véhicule. */
    protected abstract TypeSection[] typesPermis();

    protected abstract Section creerSection(TypeSection type, ConfigurationSection config);

    /** Retrouve un type de section par son code (ex. "E"), ou null si ce véhicule n'en a pas. */
    public TypeSection trouverTypeSection(String nom) {
        if (nom == null || nom.isBlank()) return null;
        for (TypeSection t : typesPermis()) {
            if (Character.toUpperCase(nom.trim().charAt(0)) == t.getCode()) return t;
        }
        return null;
    }

    /** Remplace toutes les sections par celles décrites. */
    public void configurerSections(List<ConfigurationSection> config) {
        if (config.isEmpty()) throw new IllegalArgumentException("Ajoutez au moins une section.");
        List<Section> nouvelles = new ArrayList<>();
        for (ConfigurationSection c : config) {
            TypeSection t = trouverTypeSection(String.valueOf(c.codeType()));
            if (t == null) throw new IllegalArgumentException("Section " + c.codeType() + " impossible pour ce véhicule.");
            for (Section s : nouvelles) {
                if (s.getType() == t) throw new IllegalArgumentException("La section " + t.getCode() + " est en double.");
            }
            nouvelles.add(creerSection(t, c));
        }
        sections.clear();
        sections.addAll(nouvelles);
    }
}
