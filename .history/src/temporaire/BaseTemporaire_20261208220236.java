package temporaire;

import domaine.exploitants.TypeExploitant;
import domaine.localisation.TypeLieu;
import domaine.voyages.TypeVoyage;
import generique.observation.DatabaseSystem;

import java.time.LocalDateTime;
import java.util.*;

/**
 * TEMPORAIRE : donnees inventees pour faire fonctionner l'interface en
 * attendant le code du domaine. Tout ce paquet disparait a l'integration.
 *
 * Elle joue aussi le role du sujet (elle herite de DatabaseSystem) :
 * a l'integration, c'est DatabaseSystemVoyage qui prend ce role.
 */
public final class BaseTemporaire extends DatabaseSystem {

    private static final BaseTemporaire INSTANCE = new BaseTemporaire();

    public static BaseTemporaire get() {
        return INSTANCE;
    }

    public static final class Lieu {
        public TypeLieu type; public String code, ville;
        Lieu(TypeLieu type, String code, String ville) { this.type = type; this.code = code; this.ville = ville; }
    }

    public static final class Exploitant {
        public TypeExploitant type; public String code, nom; public double pleinTarif;
        Exploitant(TypeExploitant type, String code, String nom, double pleinTarif) {
            this.type = type; this.code = code; this.nom = nom; this.pleinTarif = pleinTarif;
        }
    }

    public static final class Section {
        public String type, disposition; public int places, capacite; public double pourcentage;
        public Section(String type, String disposition, int places, double pourcentage, int capacite) {
            this.type = type; this.disposition = disposition; this.places = places;
            this.pourcentage = pourcentage; this.capacite = capacite;
        }
    }

    public static final class Voyage {
        public TypeVoyage type; public String numero, exploitant, vehicule;
        public List<String> lieux; public LocalDateTime depart, arrivee;
        Voyage(TypeVoyage type, String numero, String exploitant, String vehicule,
               List<String> lieux, LocalDateTime depart, LocalDateTime arrivee) {
            this.type = type; this.numero = numero; this.exploitant = exploitant; this.vehicule = vehicule;
            this.lieux = lieux; this.depart = depart; this.arrivee = arrivee;
        }
    }

    public static final class Reservation {
        public String numero, voyage, section, place; public double prix;
        public LocalDateTime echeance; public boolean payee;
        Reservation(String numero, String voyage, String section, String place, double prix, LocalDateTime echeance) {
            this.numero = numero; this.voyage = voyage; this.section = section;
            this.place = place; this.prix = prix; this.echeance = echeance;
        }
        public boolean estActive(LocalDateTime t) { return payee || t.isBefore(echeance); }
    }

    public final Map<String, Lieu> lieux = new LinkedHashMap<>();
    public final Map<String, Exploitant> exploitants = new LinkedHashMap<>();
    public final Map<String, List<Section>> vehicules = new LinkedHashMap<>();
    public final Map<String, Voyage> voyages = new LinkedHashMap<>();
    public final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int prochainNumero = 1000;

    private BaseTemporaire() {
        lieu(TypeLieu.AEROPORT, "YUL", "Montreal"); lieu(TypeLieu.AEROPORT, "YYZ", "Toronto");
        lieu(TypeLieu.AEROPORT, "YVR", "Vancouver");
        lieu(TypeLieu.GARE, "MTL", "Montreal"); lieu(TypeLieu.GARE, "OTT", "Ottawa"); lieu(TypeLieu.GARE, "QBC", "Quebec");
        lieu(TypeLieu.PORT, "PMT", "Montreal"); lieu(TypeLieu.PORT, "PQC", "Quebec"); lieu(TypeLieu.PORT, "PHF", "Halifax");

        exploitants.put("AIRC", new Exploitant(TypeExploitant.COMPAGNIE_AERIENNE, "AIRC", "Air Canada", 400));
        exploitants.put("VIAR", new Exploitant(TypeExploitant.LIGNE_TRAIN, "VIAR", "Via Rail", 120));
        exploitants.put("CRUZ", new Exploitant(TypeExploitant.COMPAGNIE_CROISIERE, "CRUZ", "Croisieres du Nord", 900));

        vehicules.put("A320", new ArrayList<>(List.of(new Section("F", "ETROIT", 12, 1.0, 0), new Section("E", "LARGE", 120, 0.5, 0))));
        vehicules.put("B737", new ArrayList<>(List.of(new Section("A", "CONFORT", 20, 0.75, 0), new Section("E", "LARGE", 150, 0.5, 0))));
        vehicules.put("CRJ9", new ArrayList<>(List.of(new Section("E", "MOYEN", 76, 0.5, 0))));
        vehicules.put("TR01", new ArrayList<>(List.of(new Section("P", "CONFORT", 40, 1.0, 0), new Section("E", "MOYEN", 200, 0.6, 0))));
        vehicules.put("TR02", new ArrayList<>(List.of(new Section("E", "MOYEN", 200, 0.6, 0))));
        vehicules.put("TR03", new ArrayList<>(List.of(new Section("P", "CONFORT", 30, 1.0, 0))));
        vehicules.put("NAV1", new ArrayList<>(List.of(new Section("I", "AUCUNE", 50, 0.5, 4), new Section("S", "AUCUNE", 10, 0.9, 2))));
        vehicules.put("NAV2", new ArrayList<>(List.of(new Section("O", "AUCUNE", 40, 0.75, 4))));
        vehicules.put("NAV3", new ArrayList<>(List.of(new Section("I", "AUCUNE", 60, 0.5, 4))));

        voyage(TypeVoyage.VOL, "AC101", "AIRC", "A320", "2026-12-20T08:00", "2026-12-20T09:15", "YUL", "YYZ");
        voyage(TypeVoyage.VOL, "AC202", "AIRC", "B737", "2026-12-21T10:00", "2026-12-21T12:30", "YYZ", "YVR");
        voyage(TypeVoyage.VOL, "AC303", "AIRC", "CRJ9", "2026-12-22T07:00", "2026-12-22T10:00", "YUL", "YVR");
        voyage(TypeVoyage.TRAJET, "VR11", "VIAR", "TR01", "2026-12-20T07:30", "2026-12-20T13:00", "MTL", "OTT", "QBC");
        voyage(TypeVoyage.TRAJET, "VR22", "VIAR", "TR02", "2026-12-21T09:00", "2026-12-21T12:15", "QBC", "MTL");
        voyage(TypeVoyage.TRAJET, "VR33", "VIAR", "TR03", "2026-12-22T16:00", "2026-12-22T18:00", "OTT", "MTL");
        voyage(TypeVoyage.ITINERAIRE, "CN1", "CRUZ", "NAV1", "2026-12-20T18:00", "2026-12-27T09:00", "PMT", "PQC", "PHF", "PMT");
        voyage(TypeVoyage.ITINERAIRE, "CN2", "CRUZ", "NAV2", "2026-12-23T18:00", "2026-12-26T09:00", "PHF", "PQC");
        voyage(TypeVoyage.ITINERAIRE, "CN3", "CRUZ", "NAV3", "2026-12-28T18:00", "2026-12-30T09:00", "PQC", "PMT");
    }

    private void lieu(TypeLieu t, String code, String ville) { lieux.put(code, new Lieu(t, code, ville)); }

    private void voyage(TypeVoyage t, String num, String exp, String veh, String dep, String arr, String... lieuxCodes) {
        voyages.put(num, new Voyage(t, num, exp, veh, new ArrayList<>(List.of(lieuxCodes)),
                LocalDateTime.parse(dep), LocalDateTime.parse(arr)));
    }

    // ---------------------------------------------------------------- outils

    public synchronized String nouveauNumero(String prefixe) {
        return prefixe + (prochainNumero++);
    }

    public void creerLieu(TypeLieu t, String code, String ville) { lieu(t, code, ville); }

    public Voyage creerVoyage(TypeVoyage t, String num, String exp, String veh, List<String> lieuxCodes,
                              LocalDateTime dep, LocalDateTime arr) {
        Voyage v = new Voyage(t, num, exp, veh, new ArrayList<>(lieuxCodes), dep, arr);
        voyages.put(num, v);
        return v;
    }

    public void creerExploitant(TypeExploitant t, String code, String nom, double tarif) {
        exploitants.put(code, new Exploitant(t, code, nom, tarif));
    }

    public Reservation creerReservation(String voyage, String section, String place, double prix, LocalDateTime echeance) {
        Reservation r = new Reservation(nouveauNumero("R"), voyage, section, place, prix, echeance);
        reservations.put(r.numero, r);
        return r;
    }

    public Section section(Voyage v, String type) {
        List<Section> ss = vehicules.get(v.vehicule);
        if (ss == null) return null;
        for (Section s : ss) if (s.type.equalsIgnoreCase(type)) return s;
        return null;
    }

    public int reservees(Voyage v, String section, LocalDateTime t) {
        int n = 0;
        for (Reservation r : reservations.values()) {
            if (r.voyage.equals(v.numero) && r.section.equalsIgnoreCase(section) && r.estActive(t)) n++;
        }
        return n;
    }

    /** Signale un changement a toutes les vues (a l'integration : setState() du sujet). */
    public void changement() {
        notifyObservers();
    }

    // ---------------------------------------------------- listes d'affichage
    // A l'integration, lignesVoyagesAdmin() est remplacee par
    // catalogue.accepter(new VisiteurAdmin()). Les deux autres n'existent pas
    // dans le design : il faudra une operation de consultation pour les lister.

    public List<String> lignesVoyagesAdmin() {
        List<String> res = new ArrayList<>();
        for (Voyage v : voyages.values()) res.add(ligneAdmin(v));
        return res;
    }

    public String ligneAdmin(Voyage v) {
        LocalDateTime t = LocalDateTime.now();
        StringBuilder sb = new StringBuilder(String.format("%-10s %-6s %-16s %s -> %s  %s/%s",
                v.type, v.numero, String.join("-", v.lieux), v.depart.toString().replace('T', ' '),
                v.arrivee.toString().replace('T', ' '), v.exploitant, v.vehicule));
        for (Section s : vehicules.getOrDefault(v.vehicule, List.of())) {
            sb.append(String.format("  | %s %d/%d", s.type, reservees(v, s.type, t), s.places));
        }
        return sb.toString();
    }

    public List<String[]> lignesLieux() {
        List<String[]> res = new ArrayList<>();
        for (Lieu l : lieux.values()) res.add(new String[]{l.type.name(), l.code, l.ville});
        return res;
    }

    public List<String[]> lignesExploitants() {
        List<String[]> res = new ArrayList<>();
        for (Exploitant e : exploitants.values()) {
            res.add(new String[]{e.type.name(), e.code, e.nom, String.format("%.2f $", e.pleinTarif)});
        }
        return res;
    }
}
