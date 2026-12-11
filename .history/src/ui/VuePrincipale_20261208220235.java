package ui;

import generique.observation.DatabaseSystem;
import temporaire.BaseTemporaire;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Fenetre principale (bonus) : chaque clic ouvre une nouvelle fenetre.
 * Toutes les fenetres s'inscrivent aupres du meme sujet, donc chaque
 * changement fait dans l'une se voit dans les autres.
 */
public class VuePrincipale extends JFrame {

    private int nbClients = 0;
    private int nbAdmins = 0;

    public VuePrincipale(DatabaseSystem sujet) {
        super("Systeme de reservation de voyages");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton admin = Ui.bouton("Ouvrir une fenetre administrateur", true);
        JButton client = Ui.bouton("Ouvrir une fenetre client", true);
        admin.setPreferredSize(new Dimension(320, 48));
        client.setPreferredSize(new Dimension(320, 48));
        admin.addActionListener(e -> new VueAdministrateur(sujet, ++nbAdmins).setVisible(true));
        client.addActionListener(e -> new VueClient(sujet, ++nbClients).setVisible(true));

        JPanel boutons = new JPanel(new GridLayout(2, 1, 12, 12));
        boutons.setBorder(new EmptyBorder(24, 40, 12, 40));
        boutons.add(admin);
        boutons.add(client);

        JLabel note = new JLabel("<html><center>Plusieurs fenetres peuvent etre ouvertes en meme temps.<br>"
                + "Chaque changement se voit dans toutes les autres.</center></html>", SwingConstants.CENTER);
        note.setBorder(new EmptyBorder(0, 20, 20, 20));
        note.setForeground(new Color(0x55606E));

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(Ui.entete("Reservations", "Vols, trajets en train et croisieres"), BorderLayout.NORTH);
        contenu.add(boutons, BorderLayout.CENTER);
        contenu.add(note, BorderLayout.SOUTH);
        setContentPane(contenu);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.installerApparence();
            // A l'integration : remplacer par le vrai sujet (DatabaseSystemVoyage).
            new VuePrincipale(BaseTemporaire.get()).setVisible(true);
        });
    }
}
