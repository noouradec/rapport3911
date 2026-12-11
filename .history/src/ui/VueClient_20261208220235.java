package ui;

import controleurs.*;
import domaine.reservations.Priorite;
import domaine.voyages.TypeVoyage;
import generique.observation.DatabaseSystem;
import generique.observation.Observer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.List;

/**
 * Vue du client (observateur concret). Recherche, reservation et paiement.
 * A chaque notification, la derniere recherche est relancee, donc les places
 * libres et les nouveaux voyages s'affichent sans rien faire.
 */
public class VueClient extends JFrame implements Observer {

    private final DatabaseSystem subject;
    private final ControleurRecherche controleurRecherche = new ControleurRecherche();
    private final ControleurReservation controleurReservation = new ControleurReservation();
    private final ControleurPaiement controleurPaiement = new ControleurPaiement();

    private final JComboBox<TypeVoyage> type = new JComboBox<>(TypeVoyage.values());
    private final JTextField origine = new JTextField(8);
    private final JTextField destination = new JTextField(8);
    private final JTextField date = new JTextField(10);
    private final JTextField section = new JTextField("E", 4);
    private final JComboBox<Priorite> priorite = new JComboBox<>(Priorite.values());

    private final DefaultTableModel resultats = Ui.modele("Numero", "Origine", "Destination", "Depart",
            "Arrivee", "Duree", "Places libres", "Prix", "Exploitant");
    private final JTable tableResultats = Ui.table(resultats);
    private final DefaultTableModel reservations = Ui.modele("Reservation", "Voyage", "Place", "Prix", "Payer avant", "Etat");
    private final JTable tableReservations = Ui.table(reservations);
    private final JLabel statut = Ui.barreStatut();

    private InfosRecherche derniereRecherche;

    public VueClient(DatabaseSystem subject, int numero) {
        super("Client " + numero);
        this.subject = subject;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        priorite.setSelectedItem(Priorite.AUCUNE);
        date.setToolTipText("AAAA-MM-JJ, laisser vide pour toutes les dates");
        origine.setToolTipText("Code du lieu, laisser vide pour toutes les origines");

        JButton rechercher = Ui.bouton("Rechercher", true);
        rechercher.addActionListener(e -> rechercher());
        JButton reserver = Ui.bouton("Reserver", true);
        reserver.addActionListener(e -> reserver());
        JButton payer = Ui.bouton("Payer", false);
        payer.addActionListener(e -> payer());

        Ui.Formulaire recherche = new Ui.Formulaire("Recherche")
                .champ("Type de voyage", type)
                .champ("Origine (code)", origine)
                .champ("Destination (code)", destination)
                .champ("Date de depart", date)
                .champ("Section", section)
                .boutons(rechercher)
                .fin();
        Ui.Formulaire reservation = new Ui.Formulaire("Reservation")
                .champ("Priorite de siege", priorite)
                .boutons(reserver, payer)
                .fin();

        reserver.setToolTipText("Reserve une place sur le voyage choisi dans la liste");
        payer.setToolTipText("Paie la reservation choisie dans « Mes reservations »");
        int[] largeurs = {70, 70, 85, 130, 130, 60, 95, 80, 140};
        for (int i = 0; i < largeurs.length; i++) {
            tableResultats.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        tableReservations.getColumnModel().getColumn(4).setPreferredWidth(130);

        JPanel gauche = new JPanel(new GridLayout(2, 1, 0, 8));
        gauche.setPreferredSize(new Dimension(300, 0));
        gauche.add(recherche);
        gauche.add(reservation);

        JSplitPane droite = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                Ui.defilement(tableResultats, "Voyages trouves"),
                Ui.defilement(tableReservations, "Mes reservations"));
        droite.setResizeWeight(0.65);
        droite.setBorder(null);

        JPanel centre = new JPanel(new BorderLayout(10, 0));
        centre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centre.add(gauche, BorderLayout.WEST);
        centre.add(droite, BorderLayout.CENTER);

        add(Ui.entete("Client " + numero, "Rechercher, reserver et payer un voyage"), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(statut, BorderLayout.SOUTH);
        setSize(1200, 640);
        setLocationByPlatform(true);

        subject.attach(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                subject.detach(VueClient.this);
            }
        });
    }

    // ------------------------------------------------------------ Observer

    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (derniereRecherche != null) {
                afficherResultats(controleurRecherche.rechercher(derniereRecherche));
            }
        });
    }

    // ------------------------------------------------------------ actions

    private void rechercher() {
        try {
            String d = date.getText().trim();
            derniereRecherche = new InfosRecherche((TypeVoyage) type.getSelectedItem(),
                    origine.getText().trim().toUpperCase(), destination.getText().trim().toUpperCase(),
                    d.isEmpty() ? null : LocalDate.parse(d), section.getText().trim().toUpperCase());
            List<DetailsVoyage> voyages = controleurRecherche.rechercher(derniereRecherche);
            afficherResultats(voyages);
            afficherMessage(voyages.isEmpty() ? "Aucun voyage ne correspond a la recherche."
                    : voyages.size() + " voyage(s) trouve(s).", !voyages.isEmpty());
        } catch (RuntimeException ex) {
            afficherMessage("Date invalide : utilisez le format AAAA-MM-JJ.", false);
        }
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
                    derniereRecherche.typeSection(), (Priorite) priorite.getSelectedItem());
            afficherConfirmationReservation(d);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), false);
        }
    }

    private void payer() {
        int i = tableReservations.getSelectedRow();
        if (i < 0) {
            afficherMessage("Choisissez une reservation dans « Mes reservations ».", false);
            return;
        }
        String numero = (String) reservations.getValueAt(i, 0);
        JTextField noms = new JTextField(18);
        JTextField courriel = new JTextField(18);
        JTextField passeport = new JTextField(18);
        JTextField carte = new JTextField(18);
        Ui.Formulaire f = new Ui.Formulaire("Reservation " + numero)
                .champ("Nom complet", noms)
                .champ("Courriel", courriel)
                .champ("No de passeport", passeport)
                .champ("No de carte", carte);
        if (JOptionPane.showConfirmDialog(this, f, "Paiement", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            RecuPaiement recu = controleurPaiement.payer(new InfosPaiement(numero, noms.getText().trim(),
                    courriel.getText().trim(), passeport.getText().trim(), carte.getText().trim()));
            reservations.setValueAt("Payee", i, 5);
            afficherConfirmationPaiement(recu);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), false);
        }
    }

    // ------------------------------------------------- operations du design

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
        afficherMessage("Reservation " + d.numeroReservation() + " creee (place " + d.place()
                + "). Payez-la avant " + d.echeance().format(Ui.DATE_HEURE) + " pour la confirmer.", true);
    }

    public void afficherConfirmationPaiement(RecuPaiement recu) {
        afficherMessage(String.format("Paiement de %.2f $ accepte. Confirmation : %s", recu.montant(),
                recu.numeroConfirmation()), true);
        JOptionPane.showMessageDialog(this, String.format(
                "<html><b>Recu de paiement</b><br><br>Reservation : %s<br>Montant : %.2f $<br>Confirmation : %s</html>",
                recu.numeroReservation(), recu.montant(), recu.numeroConfirmation()),
                "Paiement accepte", JOptionPane.INFORMATION_MESSAGE);
    }

    public void afficherMessage(String message, boolean succes) {
        if (succes) Ui.succes(statut, message); else Ui.erreur(statut, message);
    }
}
