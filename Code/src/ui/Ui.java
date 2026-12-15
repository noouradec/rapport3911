package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;

/** Outils d'apparence communs aux vues (couleurs, en-tetes, formulaires). */
final class Ui {

    static final Color BLEU = new Color(0x1F3A5F);
    static final Color BLEU_CLAIR = new Color(0xDCE6F2);
    static final Color FOND = new Color(0xF5F7FA);
    static final Color VERT = new Color(0x2E7D32);
    static final Color ROUGE = new Color(0xB3261E);
    static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() { }

    /**
     * Taille de départ d'une fenêtre : 90 % de la zone utile de l'écran (sans la barre des tâches),
     * mais au moins la taille donnée, sauf si l'écran est plus petit.
     */
    static void tailleSelonEcran(Window f, int largeurMin, int hauteurMin) {
        Rectangle zone = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int largeur = Math.min(zone.width, Math.max(largeurMin, zone.width * 9 / 10));
        int hauteur = Math.min(zone.height, Math.max(hauteurMin, zone.height * 9 / 10));
        f.setSize(largeur, hauteur);
    }

    /** Liste dont l'infobulle montre la ligne survolée en entier, utile quand elle dépasse la largeur visible. */
    static JList<String> listeAvecInfobulle(ListModel<String> modele) {
        JList<String> liste = new JList<>(modele) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int i = locationToIndex(e.getPoint());
                if (i < 0 || !getCellBounds(i, i).contains(e.getPoint())) return null;
                return getModel().getElementAt(i);
            }
        };
        ToolTipManager.sharedInstance().registerComponent(liste);
        return liste;
    }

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

    /** Champ date + heure avec fleches (format AAAA-MM-JJ HH:MM). */
    static JSpinner champDateHeure() {
        LocalDateTime defaut = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0).withNano(0);
        JSpinner s = new JSpinner(new SpinnerDateModel(versDate(defaut), null, null, java.util.Calendar.MINUTE));
        s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd HH:mm"));
        return s;
    }

    /** Sections possibles selon le type de voyage (code - nom). */
    static String[] sectionsPour(domaine.voyages.TypeVoyage t) {
        return switch (t) {
            case VOL -> new String[]{"F - Première classe", "A - Affaires", "P - Économie premium", "E - Économique"};
            case TRAJET -> new String[]{"P - Première classe", "E - Économique"};
            case ITINERAIRE -> new String[]{"S - Suite", "D - Deluxe", "F - Famille", "O - Vue sur l'océan", "I - Intérieure"};
        };
    }

    /** Code au debut d'un libelle "CODE - nom". */
    static String codeDe(Object libelle) {
        return libelle == null ? "" : libelle.toString().split(" - ")[0].trim().toUpperCase();
    }

    /** Champ date seule avec fleches (format AAAA-MM-JJ). */
    static JSpinner champDate() {
        JSpinner s = new JSpinner(new SpinnerDateModel(versDate(LocalDate.now().atStartOfDay()), null, null,
                java.util.Calendar.DAY_OF_MONTH));
        s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd"));
        return s;
    }

    static LocalDate lireDate(JSpinner s) {
        return lireDateHeure(s).toLocalDate();
    }

    static LocalDateTime lireDateHeure(JSpinner s) {
        try {
            s.commitEdit();
        } catch (java.text.ParseException e) {
            throw new IllegalArgumentException("Date invalide : utilisez AAAA-MM-JJ HH:MM.");
        }
        return LocalDateTime.ofInstant(((Date) s.getValue()).toInstant(), ZoneId.systemDefault());
    }

    static void ecrireDateHeure(JSpinner s, LocalDateTime t) {
        s.setValue(versDate(t));
    }

    private static Date versDate(LocalDateTime t) {
        return Date.from(t.atZone(ZoneId.systemDefault()).toInstant());
    }

    /** Remplace le contenu d'une liste deroulante en gardant l'element choisi s'il existe encore. */
    static void remplirListe(JComboBox<String> liste, Collection<String> elements) {
        Object choisi = liste.getSelectedItem();
        liste.removeAllItems();
        for (String e : elements) liste.addItem(e);
        if (choisi != null && (liste.isEditable() || elements.contains(choisi.toString()))) liste.setSelectedItem(choisi);
        else if (liste.isEditable()) liste.setSelectedItem(null);   // liste saisissable : vide au depart
    }

    /** Met un panneau dans une zone defilante verticale qui suit la largeur disponible. */
    static JScrollPane defilementVertical(JComponent contenu) {
        PanneauLargeurVue p = new PanneauLargeurVue(new BorderLayout());
        p.add(contenu, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(p, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Panneau qui prend la largeur de la zone visible (pas de debordement a droite). */
    static final class PanneauLargeurVue extends JPanel implements Scrollable {
        PanneauLargeurVue(LayoutManager l) { super(l); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Demande « Etes-vous sur ? » avant une suppression. Renvoie true si l'utilisateur confirme. */
    static boolean confirmerSuppression(Component parent, String quoi) {
        Object[] choix = {"Oui, supprimer", "Annuler"};
        int r = JOptionPane.showOptionDialog(parent,
                "<html>Êtes-vous sûr de vouloir supprimer " + quoi + " ?</html>",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, choix, choix[1]);   // « Annuler » choisi par defaut
        return r == 0;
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
        statut.setText(message == null || message.isBlank() ? "Opération impossible." : message);
    }

    static JTable table(DefaultTableModel modele) {
        JTable t = new JTable(modele);
        t.setRowHeight(26);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Table qui affiche un message gris au centre tant qu'elle est vide. */
    static JTable table(DefaultTableModel modele, String messageSiVide) {
        JTable t = new JTable(modele) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() > 0) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x8A929C));
                g2.setFont(getFont().deriveFont(Font.ITALIC, 14f));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(messageSiVide)) / 2;
                int y = Math.max(40, getParent() == null ? 40 : getParent().getHeight() / 2);
                g2.drawString(messageSiVide, Math.max(10, x), y);
                g2.dispose();
            }
        };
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
            JLabel l = new JLabel(etiquette);
            Dimension pl = l.getPreferredSize();
            l.setPreferredSize(new Dimension(pl.width + 8, pl.height));   // marge : le texte n'est jamais coupe
            l.setMinimumSize(l.getPreferredSize());
            add(l, c);
            c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 0, 4, 0);
            // largeur de base modeste : le champ s'etire ensuite pour remplir le formulaire
            Dimension d = composant.getPreferredSize();
            if (d.width > 120) composant.setPreferredSize(new Dimension(120, d.height));
            add(composant, c);
            ligne++;
            return this;
        }

        /** Petite ligne d'aide grise sous le dernier champ ajoute. */
        Formulaire aide(String texte) {
            JLabel l = new JLabel("<html><div style='width:140px'>" + texte + "</div></html>");
            l.setForeground(new Color(0x6B7480));
            l.setFont(l.getFont().deriveFont(11.5f));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 1; c.gridy = ligne; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(0, 2, 4, 0);
            add(l, c);
            ligne++;
            return this;
        }

        Formulaire boutons(JButton... boutons) {
            JPanel p = new JPanel(new GridLayout(0, Math.min(2, boutons.length), 6, 6));
            p.setOpaque(false);
            for (JButton b : boutons) p.add(b);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = ligne; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(10, 0, 4, 0);
            add(p, c);
            ligne++;
            return this;
        }

        Formulaire fin() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = ligne; c.weighty = 1; c.gridwidth = 2;
            add(Box.createGlue(), c);
            return this;
        }
    }
}
