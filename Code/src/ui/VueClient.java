package ui;

import controleurs.*;
import domaine.localisation.LieuTransport;
import domaine.reservations.ServiceDisponibilite;
import domaine.vehicules.Priorite;
import domaine.voyages.DatabaseSystemVoyage;
import domaine.voyages.Voyage;
import ui.affichage.VisiteurClient;
import domaine.voyages.TypeVoyage;
import generique.observation.Observer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import domaine.localisation.TypeLieu;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Vue du client (observateur concret). Recherche, reservation et paiement.
 * A chaque notification, la derniere recherche est relancee, donc les places
 * libres et les nouveaux voyages s'affichent sans rien faire.
 */
public class VueClient extends JFrame implements Observer {

    private final DatabaseSystemVoyage subject;
    private final ControleurRecherche controleurRecherche;
    private final ControleurReservation controleurReservation;
    private final ControleurPaiement controleurPaiement;
    private final ServiceDisponibilite disponibilite;
    private final JButton precedente = Ui.bouton("Précédente", false);

    private static final String TOUS = "(tous)";

    private final JComboBox<TypeVoyage> type = new JComboBox<>(TypeVoyage.values());
    private final JComboBox<String> origine = new JComboBox<>();
    private final JComboBox<String> destination = new JComboBox<>();
    private final JCheckBox toutesDates = new JCheckBox("Toutes les dates", true);
    private final JSpinner date = Ui.champDate();
    private final JComboBox<String> section = new JComboBox<>();
    private final JComboBox<String> priorite = new JComboBox<>(new String[]{"Pas de préférence", "Fenêtre", "Allée"});

    private final DefaultTableModel resultats = Ui.modele("Numéro", "Origine", "Destination", "Départ",
            "Arrivée", "Durée", "Places libres", "Prix", "Exploitant");
    private final JTable tableResultats = Ui.table(resultats,
            "Lancez une recherche à gauche : les voyages s'afficheront ici.");
    private final DefaultTableModel reservations = Ui.modele("Réservation", "Voyage", "Place", "Prix", "Payer avant", "État");
    private final JTable tableReservations = Ui.table(reservations, "Aucune réservation pour l'instant.");
    private final JLabel voyageChoisi = new JLabel();
    private final JLabel statut = Ui.barreStatut();

    private InfosRecherche derniereRecherche;

    public VueClient(Systeme systeme, int numero) {
        super("Client " + numero);
        this.subject = systeme.getSujet();
        this.controleurRecherche = new ControleurRecherche(systeme);
        this.controleurReservation = new ControleurReservation(systeme);
        this.controleurPaiement = new ControleurPaiement(systeme);
        this.disponibilite = new ServiceDisponibilite(systeme.getReservations());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        date.setEnabled(false);
        date.setToolTipText("AAAA-MM-JJ : tapez ou utilisez les flèches");
        toutesDates.setOpaque(false);
        toutesDates.addActionListener(e -> date.setEnabled(!toutesDates.isSelected()));
        type.addActionListener(e -> changerType());
        changerType();

        JButton rechercher = Ui.bouton("Rechercher", true);
        rechercher.addActionListener(e -> rechercher());
        precedente.setEnabled(false);
        precedente.setToolTipText("Revient aux critères de la recherche d'avant (patron Memento)");
        precedente.addActionListener(e -> recherchePrecedente());
        JButton disponibilites = Ui.bouton("Disponibilités de la section", false);
        disponibilites.setToolTipText("Tous les voyages de ce type qui ont encore de la place dans la section choisie");
        disponibilites.addActionListener(e -> verifierDisponibilites());
        JButton reserver = Ui.bouton("Réserver le voyage choisi", true);
        reserver.addActionListener(e -> reserver());
        JButton payer = Ui.bouton("Payer la réservation choisie", false);
        payer.addActionListener(e -> payer());

        Ui.Formulaire recherche = new Ui.Formulaire("1. Rechercher un voyage")
                .champ("Type de voyage", type)
                .champ("Départ de", origine)
                .champ("Arrivée à", destination)
                .champ("Date de départ", toutesDates)
                .champ("", date)
                .champ("Section", section)

                .boutons(rechercher, precedente)
                .boutons(disponibilites);
        voyageChoisi.setFont(voyageChoisi.getFont().deriveFont(Font.BOLD));
        majVoyageChoisi();
        tableResultats.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) majVoyageChoisi();
        });
        tableResultats.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tableResultats.getSelectedRow() >= 0) reserver();
            }
        });

        Ui.Formulaire reservation = new Ui.Formulaire("2. Réserver, puis 3. Payer")
                .champ("Voyage", voyageChoisi)
                .aide("Cliquez sur un voyage dans la liste de droite.")
                .champ("Préférence de siège", priorite)
                .boutons(reserver)
                .aide("Ensuite, payez dans les 24 h :")
                .boutons(payer);

        reserver.setToolTipText("Réserve une place sur le voyage choisi dans « Voyages trouvés »");
        payer.setToolTipText("Paie la réservation choisie dans « Mes réservations »");
        int[] largeurs = {70, 70, 85, 130, 130, 60, 95, 80, 140};
        for (int i = 0; i < largeurs.length; i++) {
            tableResultats.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        tableReservations.getColumnModel().getColumn(4).setPreferredWidth(130);

        // Les deux blocs gardent leur hauteur naturelle ; une barre de defilement apparait si la fenetre est trop basse.
        JPanel pile = new JPanel();
        pile.setLayout(new BoxLayout(pile, BoxLayout.Y_AXIS));
        pile.add(recherche);
        pile.add(Box.createVerticalStrut(10));
        pile.add(reservation);
        JScrollPane gauche = Ui.defilementVertical(pile);
        gauche.setPreferredSize(new Dimension(360, 0));

        JSplitPane droite = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                Ui.defilement(tableResultats, "Voyages trouvés : cliquez sur une ligne pour choisir le voyage (double-clic = réserver)"),
                Ui.defilement(tableReservations, "Mes réservations : cliquez sur une ligne pour la payer"));
        droite.setResizeWeight(0.65);
        droite.setBorder(null);

        JPanel centre = new JPanel(new BorderLayout(10, 0));
        centre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centre.add(gauche, BorderLayout.WEST);
        centre.add(droite, BorderLayout.CENTER);

        add(Ui.entete("Client " + numero, "Rechercher, réserver et payer un voyage"), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(statut, BorderLayout.SOUTH);
        Ui.tailleSelonEcran(this, 1260, 760);
        afficherMessage("Choisissez vos critères à gauche, puis cliquez sur Rechercher.", true);
        setLocationByPlatform(true);

        subject.attach(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                subject.detach(VueClient.this);
            }
        });
    }

    // Observer

    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            remplirLieux();
            if (derniereRecherche != null) {
                afficherResultats(controleurRecherche.rechercher(derniereRecherche));
            }
        });
    }

    //actions

    /** Les lieux et les sections proposes dependent du type de voyage. */
    private void changerType() {
        TypeVoyage t = (TypeVoyage) type.getSelectedItem();
        section.removeAllItems();
        for (String s : Ui.sectionsPour(t)) section.addItem(s);
        section.setSelectedIndex(section.getItemCount() - 1);   // la moins chere par defaut
        priorite.setEnabled(t != TypeVoyage.ITINERAIRE);
        priorite.setToolTipText(t == TypeVoyage.ITINERAIRE ? "Pas de préférence de siège pour une cabine" : null);
        origine.removeAllItems();
        destination.removeAllItems();
        remplirLieux();
    }


    /** Remplit Depart de / Arrivee a avec les lieux du bon type (aeroports, gares ou ports). */
    private void remplirLieux() {
        TypeLieu tl = switch ((TypeVoyage) type.getSelectedItem()) {
            case VOL -> TypeLieu.AEROPORT;
            case TRAJET -> TypeLieu.GARE;
            case ITINERAIRE -> TypeLieu.PORT;
        };
        // Pull (patron Observateur) : les lieux proposés sont ceux des voyages du catalogue (état du sujet)
        Map<String, String> lieux = new LinkedHashMap<>();
        for (Voyage v : subject.getState().tous()) {
            for (LieuTransport l : v.getLieux()) {
                if (l.getType() == tl) lieux.put(l.getCode(), l.getCode() + " - " + l.getVille());
            }
        }
        List<String> choix = new ArrayList<>();
        choix.add(TOUS);
        choix.addAll(lieux.values());
        Ui.remplirListe(origine, choix);
        Ui.remplirListe(destination, choix);
    }

    private static String code(JComboBox<String> liste) {
        Object o = liste.getSelectedItem();
        if (o == null || TOUS.equals(o)) return "";
        return o.toString().split(" - ")[0].trim();
    }

    private void rechercher() {
        LocalDate d;
        try {
            d = toutesDates.isSelected() ? null : Ui.lireDate(date);
        } catch (IllegalArgumentException ex) {
            afficherMessage("Date invalide : utilisez le format AAAA-MM-JJ.", false);
            return;
        }
        if (derniereRecherche != null) {
            controleurRecherche.add(derniereRecherche.establish());   // sauvegarde des critères d'avant (Memento)
        }
        derniereRecherche = new InfosRecherche((TypeVoyage) type.getSelectedItem(),
                code(origine), code(destination), d, code(section));
        precedente.setEnabled(controleurRecherche.aDesRecherchesPrecedentes());
        lancerRecherche();
    }

    /** Remet les critères de la recherche d'avant dans le formulaire et la relance. */
    private void recherchePrecedente() {
        Memento m = controleurRecherche.get();
        if (m == null || derniereRecherche == null) return;
        derniereRecherche.restore(m);
        precedente.setEnabled(controleurRecherche.aDesRecherchesPrecedentes());
        type.setSelectedItem(derniereRecherche.typeVoyage());
        choisir(origine, derniereRecherche.codeOrigine());
        choisir(destination, derniereRecherche.codeDestination());
        toutesDates.setSelected(derniereRecherche.date() == null);
        date.setEnabled(derniereRecherche.date() != null);
        if (derniereRecherche.date() != null) date.setValue(java.sql.Date.valueOf(derniereRecherche.date()));
        choisir(section, derniereRecherche.typeSection());
        lancerRecherche();
    }

    private static void choisir(JComboBox<String> liste, String code) {
        for (int i = 0; i < liste.getItemCount(); i++) {
            if (code(liste.getItemAt(i)).equals(code == null ? "" : code)) {
                liste.setSelectedIndex(i);
                return;
            }
        }
    }

    private static String code(String libelle) {
        if (libelle == null || TOUS.equals(libelle)) return "";
        return libelle.split(" - ")[0].trim();
    }

    /** Patron Visiteur : VisiteurClient parcourt le catalogue et garde les voyages qui ont de la place. */
    private void verifierDisponibilites() {
        String codeSection = code(section);
        if (codeSection.isEmpty()) return;
        VisiteurClient visiteur = new VisiteurClient(codeSection.charAt(0), disponibilite, LocalDateTime.now());
        for (Voyage v : subject.getState().tous()) {
            if (v.getType() == type.getSelectedItem()) v.accepter(visiteur);
        }
        JTextArea texte = new JTextArea(visiteur.getLignes().isEmpty() ? "Aucune place libre dans cette section."
                : String.join("\n", visiteur.getLignes()));
        texte.setEditable(false);
        texte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(texte), "Disponibilités - section " + codeSection,
                JOptionPane.PLAIN_MESSAGE);
    }

    private void lancerRecherche() {
        List<DetailsVoyage> voyages = controleurRecherche.rechercher(derniereRecherche);
        afficherResultats(voyages);
        afficherMessage(voyages.isEmpty() ? "Aucun voyage ne correspond à la recherche. Essayez d'élargir les critères."
                : voyages.size() + " voyage(s) trouvé(s). Choisissez-en un dans la liste, puis cliquez sur Réserver.",
                !voyages.isEmpty());
    }

    private void majVoyageChoisi() {
        int i = tableResultats.getSelectedRow();
        if (i < 0) {
            voyageChoisi.setText("aucun");
            voyageChoisi.setForeground(Ui.ROUGE);
        } else {
            voyageChoisi.setText(resultats.getValueAt(i, 0) + "  (" + resultats.getValueAt(i, 1) + " -> "
                    + resultats.getValueAt(i, 2) + ")");
            voyageChoisi.setForeground(Ui.VERT);
        }
    }

    private Priorite prioriteChoisie() {
        return switch (priorite.getSelectedIndex()) {
            case 1 -> Priorite.FENETRE;
            case 2 -> Priorite.AILE;
            default -> Priorite.AUCUNE;
        };
    }

    private void reserver() {
        int i = tableResultats.getSelectedRow();
        if (i < 0) {
            afficherMessage("Choisissez d'abord un voyage dans la liste.", false);
            return;
        }
        try {
            String numeroVoyage = (String) resultats.getValueAt(i, 0);
            DetailsReservation d = controleurReservation.reserver(numeroVoyage,
                    derniereRecherche.typeSection(), prioriteChoisie());
            afficherConfirmationReservation(d);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), false);
        }
    }

    private void payer() {
        int i = tableReservations.getSelectedRow();
        if (i < 0) {
            afficherMessage("Choisissez une réservation dans « Mes réservations ».", false);
            return;
        }
        String numero = (String) reservations.getValueAt(i, 0);
        JTextField noms = new JTextField(18);
        JTextField courriel = new JTextField(18);
        JTextField passeport = new JTextField(18);
        JTextField carte = new JTextField(18);
        Ui.Formulaire f = new Ui.Formulaire("Réservation " + numero + " - " + reservations.getValueAt(i, 3))
                .champ("Nom complet", noms)
                .champ("Courriel", courriel)
                .champ("No de passeport", passeport)
                .champ("No de carte de crédit", carte)
                .aide("Au moins 12 chiffres, espaces permis.");
        if (JOptionPane.showConfirmDialog(this, f, "Paiement", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            RecuPaiement recu = controleurPaiement.payer(new InfosPaiement(numero, noms.getText().trim(),
                    courriel.getText().trim(), passeport.getText().trim(), carte.getText().trim()));
            reservations.setValueAt("Payée", i, 5);
            afficherConfirmationPaiement(recu);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), false);
        }
    }

    // operations du design

    public void afficherResultats(List<DetailsVoyage> voyages) {
        String choisi = tableResultats.getSelectedRow() >= 0
                ? (String) resultats.getValueAt(tableResultats.getSelectedRow(), 0) : null;
        resultats.setRowCount(0);
        for (DetailsVoyage v : voyages) {
            resultats.addRow(new Object[]{v.numero(), v.origine(), v.destination(),
                    v.dateHeureDepart().format(Ui.DATE_HEURE), v.dateHeureArrivee().format(Ui.DATE_HEURE),
                    String.format("%dh%02d", v.duree() / 60, v.duree() % 60), v.placesDisponibles(),
                    String.format("%.2f $", v.prix()), v.exploitant()});
            if (v.numero().equals(choisi)) {
                int r = resultats.getRowCount() - 1;
                tableResultats.setRowSelectionInterval(r, r);
            }
        }
    }

    public void afficherConfirmationReservation(DetailsReservation d) {
        reservations.addRow(new Object[]{d.numeroReservation(), d.numeroVoyage(), d.place(),
                String.format("%.2f $", d.prix()), d.echeance().format(Ui.DATE_HEURE), "A payer"});
        int r = reservations.getRowCount() - 1;
        tableReservations.setRowSelectionInterval(r, r);
        afficherMessage("Réservation " + d.numeroReservation() + " créée (place " + d.place()
                + "). Payez-la avant " + d.echeance().format(Ui.DATE_HEURE) + " pour la confirmer.", true);
    }

    public void afficherConfirmationPaiement(RecuPaiement recu) {
        afficherMessage(String.format("Paiement de %.2f $ accepté. Confirmation : %s", recu.montant(),
                recu.numeroConfirmation()), true);
        JOptionPane.showMessageDialog(this, String.format(
                "<html><b>Reçu de paiement</b><br><br>Réservation : %s<br>Montant : %.2f $<br>Confirmation : %s</html>",
                recu.numeroReservation(), recu.montant(), recu.numeroConfirmation()),
                "Paiement accepté", JOptionPane.INFORMATION_MESSAGE);
    }

    public void afficherMessage(String message, boolean succes) {
        if (succes) Ui.succes(statut, message); else Ui.erreur(statut, message);
    }
}
