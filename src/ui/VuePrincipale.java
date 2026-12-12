package ui;

import controleurs.DonneesDemo;
import controleurs.Systeme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class VuePrincipale extends JFrame {

    private int nbClients = 0;
    private int nbAdmins = 0;

    public VuePrincipale(Systeme systeme) {
        super("Système de réservation de voyages");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton admin = Ui.bouton("Ouvrir une fenêtre administrateur", true);
        JButton client = Ui.bouton("Ouvrir une fenêtre client", true);
        admin.setPreferredSize(new Dimension(320, 48));
        client.setPreferredSize(new Dimension(320, 48));
        admin.addActionListener(e -> new VueAdministrateur(systeme, ++nbAdmins).setVisible(true));
        client.addActionListener(e -> new VueClient(systeme, ++nbClients).setVisible(true));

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
            Systeme systeme = new Systeme();
            DonneesDemo.charger(systeme);
            new VuePrincipale(systeme).setVisible(true);
        });
    }
}
