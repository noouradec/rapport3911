package ui;

import generique.observation.DatabaseSystem;
import temporaire.BaseTemporaire;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class VuePrincipale extends JFrame {

    private int nbClients = 0;
    private int nbAdmins = 0;

    public VuePrincipale(DatabaseSystem sujet) {
        super("Système de réservation de voyages");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton admin = Ui.bouton("Ouvrir une fenêtre administrateur", true);
        JButton client = Ui.bouton("Ouvrir une fenêtre client", true);
        admin.setPreferredSize(new Dimension(320, 48));
        client.setPreferredSize(new Dimension(320, 48));
        admin.addActionListener(e -> new VueAdministrateur(sujet, ++nbAdmins).setVisible(true));
        client.addActionListener(e -> new VueClient(sujet, ++nbClients).setVisible(true));

        JPanel boutons = new JPanel(new GridLayout(2, 1, 12, 12));
        boutons.setBorder(new EmptyBorder(24, 40, 24, 40));
        boutons.add(admin);
        boutons.add(client);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(Ui.entete("Réservations", "Vols, trajets en train et croisières"), BorderLayout.NORTH);
        contenu.add(boutons, BorderLayout.CENTER);
        setContentPane(contenu);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.installerApparence();
            // A remplacer par le vrai DatabaseSystemVoyage
            new VuePrincipale(BaseTemporaire.get()).setVisible(true);
        });
    }
}
