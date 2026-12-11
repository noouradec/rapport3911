package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/** Outils d'apparence communs aux vues (couleurs, en-tetes, formulaires). */
final class Ui {

    static final Color BLEU = new Color(0x1F3A5F);
    static final Color BLEU_CLAIR = new Color(0xDCE6F2);
    static final Color FOND = new Color(0xF5F7FA);
    static final Color VERT = new Color(0x2E7D32);
    static final Color ROUGE = new Color(0xB3261E);
    static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() { }

    static void installerApparence() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // on garde l'apparence par defaut
        }
        UIManager.put("nimbusBase", BLEU);
        UIManager.put("nimbusSelectionBackground", new Color(0x2F5D8C));
        UIManager.put("control", FOND);
        Font police = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        for (String cle : new String[]{"Label.font", "Button.font", "TextField.font", "ComboBox.font",
                "Table.font", "TableHeader.font", "TabbedPane.font", "List.font"}) {
            UIManager.put(cle, police);
        }
    }

    /** Bandeau de titre en haut d'une fenetre. */
    static JPanel entete(String titre, String sousTitre) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BLEU);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel(titre);
        t.setForeground(Color.WHITE);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 20f));
        JLabel s = new JLabel(sousTitre);
        s.setForeground(new Color(0xC9D6E8));
        JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.setOpaque(false);
        textes.add(t);
        textes.add(s);
        p.add(textes, BorderLayout.CENTER);
        return p;
    }

    static JButton bouton(String texte, boolean principal) {
        JButton b = new JButton(texte);
        if (principal) {
            b.setBackground(new Color(0x2F5D8C));
            b.setForeground(Color.WHITE);
            b.setFont(b.getFont().deriveFont(Font.BOLD));
        }
        return b;
    }

    static JLabel barreStatut() {
        JLabel l = new JLabel(" ");
        l.setBorder(new EmptyBorder(8, 18, 8, 18));
        l.setOpaque(true);
        l.setBackground(BLEU_CLAIR);
        return l;
    }

    static void succes(JLabel statut, String message) {
        statut.setForeground(VERT);
        statut.setText(message);
    }

    static void erreur(JLabel statut, String message) {
        statut.setForeground(ROUGE);
        statut.setText(message == null || message.isBlank() ? "Operation impossible." : message);
    }

    static JTable table(DefaultTableModel modele) {
        JTable t = new JTable(modele);
        t.setRowHeight(26);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    static JScrollPane defilement(Component c, String titre) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createTitledBorder(titre));
        return sp;
    }

    /** Formulaire a deux colonnes : etiquette, champ. */
    static final class Formulaire extends JPanel {
        private int ligne = 0;

        Formulaire(String titre) {
            super(new GridBagLayout());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder(titre), new EmptyBorder(6, 8, 6, 8)));
        }

        Formulaire champ(String etiquette, JComponent composant) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = ligne; c.anchor = GridBagConstraints.LINE_START;
            c.insets = new Insets(4, 0, 4, 10);
            add(new JLabel(etiquette), c);
            c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 0, 4, 0);
            add(composant, c);
            ligne++;
            return this;
        }

        Formulaire boutons(JButton... boutons) {
            JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
            p.setOpaque(false);
            for (JButton b : boutons) p.add(b);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = ligne; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(10, 0, 4, 0);
            add(p, c);
            ligne++;
            return this;
        }

        /** Pousse le contenu vers le haut. */
        Formulaire fin() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = ligne; c.weighty = 1; c.gridwidth = 2;
            add(Box.createGlue(), c);
            return this;
        }
    }
}
