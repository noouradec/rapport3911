package controleurs;

import domaine.exploitants.TypeExploitant;
import domaine.localisation.TypeLieu;
import domaine.voyages.TypeVoyage;

import java.time.LocalDateTime;
import java.util.List;

/** Données de départ de la démonstration. Tout passe par les contrôleurs, donc par les fabriques. */
public final class DonneesDemo {

    private DonneesDemo() { }

    public static void charger(Systeme s) {
        ControleurLieu lieux = new ControleurLieu(s);
        ControleurExploitant exploitants = new ControleurExploitant(s);
        ControleurSection sections = new ControleurSection(s);
        ControleurVoyage voyages = new ControleurVoyage(s);

        lieux.creerLieu(TypeLieu.AEROPORT, new InfosLieu("YUL", "Montréal"));
        lieux.creerLieu(TypeLieu.AEROPORT, new InfosLieu("YYZ", "Toronto"));
        lieux.creerLieu(TypeLieu.AEROPORT, new InfosLieu("YVR", "Vancouver"));
        lieux.creerLieu(TypeLieu.GARE, new InfosLieu("MTL", "Montréal"));
        lieux.creerLieu(TypeLieu.GARE, new InfosLieu("OTT", "Ottawa"));
        lieux.creerLieu(TypeLieu.GARE, new InfosLieu("QBC", "Québec"));
        lieux.creerLieu(TypeLieu.PORT, new InfosLieu("PMT", "Montréal"));
        lieux.creerLieu(TypeLieu.PORT, new InfosLieu("PQC", "Québec"));
        lieux.creerLieu(TypeLieu.PORT, new InfosLieu("PHF", "Halifax"));

        exploitants.creerExploitant(TypeExploitant.COMPAGNIE_AERIENNE, new InfosExploitant("AIRC", "Air Canada", 400));
        exploitants.creerExploitant(TypeExploitant.LIGNE_TRAIN, new InfosExploitant("VIAR", "Via Rail", 120));
        exploitants.creerExploitant(TypeExploitant.COMPAGNIE_CROISIERE, new InfosExploitant("CRUZ", "Croisières du Nord", 900));

        sections.configurerSections(TypeVoyage.VOL, "A320", List.of(
                new InfosSection("F", "ETROIT", 12, 1.0, 0), new InfosSection("E", "LARGE", 120, 0.5, 0)));
        sections.configurerSections(TypeVoyage.VOL, "B737", List.of(
                new InfosSection("A", "CONFORT", 20, 0.75, 0), new InfosSection("E", "LARGE", 150, 0.5, 0)));
        sections.configurerSections(TypeVoyage.VOL, "CRJ9", List.of(new InfosSection("E", "MOYEN", 76, 0.5, 0)));
        sections.configurerSections(TypeVoyage.TRAJET, "TR01", List.of(
                new InfosSection("P", "CONFORT", 40, 1.0, 0), new InfosSection("E", "MOYEN", 200, 0.6, 0)));
        sections.configurerSections(TypeVoyage.TRAJET, "TR02", List.of(new InfosSection("E", "MOYEN", 200, 0.6, 0)));
        sections.configurerSections(TypeVoyage.TRAJET, "TR03", List.of(new InfosSection("P", "CONFORT", 30, 1.0, 0)));
        sections.configurerSections(TypeVoyage.ITINERAIRE, "NAV1", List.of(
                new InfosSection("I", "AUCUNE", 50, 0.5, 4), new InfosSection("S", "AUCUNE", 10, 0.9, 2)));
        sections.configurerSections(TypeVoyage.ITINERAIRE, "NAV2", List.of(new InfosSection("O", "AUCUNE", 40, 0.75, 4)));
        sections.configurerSections(TypeVoyage.ITINERAIRE, "NAV3", List.of(new InfosSection("I", "AUCUNE", 60, 0.5, 4)));

        voyage(voyages, TypeVoyage.VOL, "AC101", "AIRC", "A320", "2026-12-20T08:00", "2026-12-20T09:15", "YUL", "YYZ");
        voyage(voyages, TypeVoyage.VOL, "AC202", "AIRC", "B737", "2026-12-21T10:00", "2026-12-21T12:30", "YYZ", "YVR");
        voyage(voyages, TypeVoyage.VOL, "AC303", "AIRC", "CRJ9", "2026-12-22T07:00", "2026-12-22T10:00", "YUL", "YVR");
        voyage(voyages, TypeVoyage.TRAJET, "VR11", "VIAR", "TR01", "2026-12-20T07:30", "2026-12-20T13:00", "MTL", "OTT", "QBC");
        voyage(voyages, TypeVoyage.TRAJET, "VR22", "VIAR", "TR02", "2026-12-21T09:00", "2026-12-21T12:15", "QBC", "MTL");
        voyage(voyages, TypeVoyage.TRAJET, "VR33", "VIAR", "TR03", "2026-12-22T16:00", "2026-12-22T18:00", "OTT", "MTL");
        voyage(voyages, TypeVoyage.ITINERAIRE, "CN1", "CRUZ", "NAV1", "2026-12-20T18:00", "2026-12-27T09:00", "PMT", "PQC", "PHF", "PMT");
        voyage(voyages, TypeVoyage.ITINERAIRE, "CN2", "CRUZ", "NAV2", "2026-12-23T18:00", "2026-12-26T09:00", "PHF", "PQC");
        voyage(voyages, TypeVoyage.ITINERAIRE, "CN3", "CRUZ", "NAV3", "2026-12-28T18:00", "2026-12-30T09:00", "PQC", "PMT");
    }

    private static void voyage(ControleurVoyage c, TypeVoyage t, String numero, String exploitant, String vehicule,
                               String depart, String arrivee, String... lieux) {
        c.creerVoyage(t, new InfosVoyage(numero, exploitant, vehicule, List.of(lieux),
                LocalDateTime.parse(depart), LocalDateTime.parse(arrivee)));
    }
}
