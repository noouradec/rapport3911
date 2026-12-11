package ui;

import commandes.*;
import controleurs.*;
import domaine.exploitants.TypeExploitant;
import domaine.localisation.TypeLieu;
import domaine.voyages.TypeVoyage;
import generique.execution.Commande;
import generique.execution.CommandeAnnulable;
import generique.execution.InvokerCommandes;
import generique.observation.DatabaseSystem;
import generique.observation.Observer;
import temporaire.BaseTemporaire;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Vue de l'administrateur (client du patron Commande et observateur concret).
 * Toutes les actions passent par une commande executee par InvokerCommandes ;
 * le bouton Annuler appelle invoker.undo(). Chaque fenetre administrateur a
 * son propre historique.
 */
public class VueAdministrateur extends JFrame implements Observer {

    private final DatabaseSystem subject;
    private final InvokerCommandes invoker = new InvokerCommandes();
    private final ControleurLieu controleurLieu = new ControleurLieu();
    private final ControleurExploitant controleurExploitant = new ControleurExploitant();
    private final ControleurVoyage controleurVoyage = new ControleurVoyage();
    private final ControleurSection controleurSection = new ControleurSection();
    private final ControleurConsultation controleurConsultation = new ControleurConsultation();

    private final JLabel statut = Ui.barreStatut();
    private final JButton annuler = Ui.bouton("Annuler la derniere operation", false);

    // Voyages
    private final DefaultListModel<String> voyages = new DefaultListModel<>();
    private final JList<String> listeVoyages = new JList<>(voyages);
    private final JComboBox<TypeVoyage> vType = new JComboBox<>(TypeVoyage.values());
    private final JTextField vNumero = new JTextField(10);
    private final JTextField vExploitant = new JTextField(10);
    private final JTextField vVehicule = new JTextField(10);
    private final JTextField vLieux = new JTextField(14);
    private final JTextField vDepart = new JTextField(14);
    private final JTextField vArrivee = new JTextField(14);
    private String voyageSelectionne;

    // Lieux
    private final DefaultTableModel lieux = Ui.modele("Type", "Code", "Ville");
    private final JTable tableLieux = Ui.table(lieux);
    private final JComboBox<TypeLieu> lType = new JComboBox<>(TypeLieu.values());
    private final JTextField lCode = new JTextField(10);
    private final JTextField lVille = new JTextField(14);
    private String lieuSelectionne;

    // Exploitants
    private final DefaultTableModel exploitants = Ui.modele("Type", "Code", "Nom", "Plein tarif");
    private final JTable tableExploitants = Ui.table(exploitants);
    private final JComboBox<TypeExploitant> eType = new JComboBox<>(TypeExploitant.values());
    private final JTextField eCode = new JTextField(10);
    private final JTextField eNom = new JTextField(14);
    private final JTextField eTarif = new JTextField(10);
    private String exploitantSelectionne;

    // Sections
    private final JTextField sVehicule = new JTextField(10);
    private final DefaultTableModel sections = new DefaultTableModel(
            new String[]{"Type", "Disposition", "Places", "% du plein tarif", "Capacite par cabine"}, 0);
    private final JTable tableSections = Ui.table(sections);

    // Consultation
    private final JComboBox<TypeLieu> cTypeLieu = new JComboBox<>(TypeLieu.values());
    private final JTextField cCodeLieu = new JTextField(8);
    private final JComboBox<TypeExploitant> cTypeExploitant = new JComboBox<>(TypeExploitant.values());
    private final JTextField cCodeExploitant = new JTextField(8);
    private final DefaultListModel<String> consultation = new DefaultListModel<>();

    public VueAdministrateur(DatabaseSystem subject, int numero) {
        super("Administrateur " + numero);
        this.subject = subject;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Voyages", ongletVoyages());
        onglets.addTab("Lieux", ongletLieux());
        onglets.addTab("Exploitants", ongletExploitants());
        onglets.addTab("Sections", ongletSections());
        onglets.addTab("Consultation", ongletConsultation());
        onglets.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        annuler.addActionListener(e -> {
            try {
                invoker.undo();
                Ui.succes(statut, "Derniere operation annulee.");
            } catch (RuntimeException ex) {
                Ui.erreur(statut, "Annulation impossible : " + ex.getMessage());
            }
            majAnnuler();
        });
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(statut, BorderLayout.CENTER);
        JPanel zoneAnnuler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        zoneAnnuler.setBackground(Ui.BLEU_CLAIR);
        zoneAnnuler.add(annuler);
        bas.add(zoneAnnuler, BorderLayout.EAST);

        add(Ui.entete("Administrateur " + numero, "Lieux, exploitants, voyages et sections"), BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setSize(1180, 660);
        setLocationByPlatform(true);

        subject.attach(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                subject.detach(VueAdministrateur.this);
            }
        });
        rafraichir();
        majAnnuler();
    }

    // ------------------------------------------------------------ Observer

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::rafraichir);
    }

    private void rafraichir() {
        consulterVoyages();
        // TEMPORAIRE : le design n'a pas d'operation pour lister tous les lieux
        // et tous les exploitants. A remplacer par celle que choisira l'equipe.
        remplir(lieux, tableLieux, BaseTemporaire.get().lignesLieux(), 1);
        remplir(exploitants, tableExploitants, BaseTemporaire.get().lignesExploitants(), 1);
    }

    /** Operation du design. A l'integration : catalogue.accepter(new VisiteurAdmin()). */
    public void consulterVoyages() {
        String choisi = listeVoyages.getSelectedValue();
        voyages.clear();
        BaseTemporaire.get().lignesVoyagesAdmin().forEach(voyages::addElement);
        if (choisi != null) listeVoyages.setSelectedValue(choisi, false);
    }

    private static void remplir(DefaultTableModel modele, JTable table, List<String[]> lignes, int colonneCle) {
        int i = table.getSelectedRow();
        String cle = i >= 0 ? (String) modele.getValueAt(i, colonneCle) : null;
        modele.setRowCount(0);
        for (String[] l : lignes) {
            modele.addRow(l);
            if (l[colonneCle].equals(cle)) {
                int r = modele.getRowCount() - 1;
                table.setRowSelectionInterval(r, r);
            }
        }
    }

    // ------------------------------------------------- execution des commandes

    /** Commande annulable : gardee dans l'historique de l'invocateur. */
    private void executer(CommandeAnnulable c, String succes) {
        try {
            invoker.execute(c);
            Ui.succes(statut, succes);
        } catch (RuntimeException ex) {
            Ui.erreur(statut, ex.getMessage());
        }
        majAnnuler();
    }

    /** Consultation : executee sans entrer dans l'historique. */
    private boolean executer(Commande c) {
        try {
            invoker.execute(c);
            return true;
        } catch (RuntimeException ex) {
            Ui.erreur(statut, ex.getMessage());
            return false;
        }
    }

    private void majAnnuler() {
        annuler.setEnabled(invoker.peutAnnuler());
    }

    private static JPanel deuxColonnes(Component gauche, JComponent droite) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        droite.setPreferredSize(new Dimension(340, 0));
        p.add(gauche, BorderLayout.CENTER);
        p.add(droite, BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------ Voyages

    private JPanel ongletVoyages() {
        listeVoyages.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        listeVoyages.setFixedCellHeight(24);
        listeVoyages.addListSelectionListener(e -> {
            String l = listeVoyages.getSelectedValue();
            if (e.getValueIsAdjusting() || l == null) return;
            String[] mots = l.trim().split("\\s+");
            chargerVoyage(TypeVoyage.valueOf(mots[0]), mots[1]);
        });
        vLieux.setToolTipText("Codes separes par des tirets, de l'origine a la destination (ex. YUL-YYZ)");
        vDepart.setToolTipText("AAAA-MM-JJ HH:MM");
        vArrivee.setToolTipText("AAAA-MM-JJ HH:MM");

        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Creer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        rechercher.addActionListener(e -> chargerVoyage((TypeVoyage) vType.getSelectedItem(), vNumero.getText().trim()));
        creer.addActionListener(e -> {
            try {
                executer(new CommandeCreerVoyage(controleurVoyage, (TypeVoyage) vType.getSelectedItem(), lireVoyage()),
                        "Voyage cree.");
            } catch (RuntimeException ex) { Ui.erreur(statut, "Date invalide : utilisez AAAA-MM-JJ HH:MM."); }
        });
        modifier.addActionListener(e -> {
            if (voyageSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un voyage."); return; }
            try {
                executer(new CommandeModifierVoyage(controleurVoyage, (TypeVoyage) vType.getSelectedItem(),
                        voyageSelectionne, lireVoyage()), "Voyage modifie.");
            } catch (RuntimeException ex) { Ui.erreur(statut, "Date invalide : utilisez AAAA-MM-JJ HH:MM."); }
        });
        supprimer.addActionListener(e -> executer(new CommandeSupprimerVoyage(controleurVoyage,
                (TypeVoyage) vType.getSelectedItem(), vNumero.getText().trim()), "Voyage supprime."));

        Ui.Formulaire f = new Ui.Formulaire("Voyage")
                .champ("Type", vType).champ("Numero", vNumero).champ("Exploitant (code)", vExploitant)
                .champ("Vehicule (code)", vVehicule).champ("Lieux (A-B-C)", vLieux)
                .champ("Depart", vDepart).champ("Arrivee", vArrivee)
                .boutons(rechercher, creer, modifier, supprimer).fin();
        return deuxColonnes(Ui.defilement(listeVoyages, "Tous les voyages (sections : reservees / places)"), f);
    }

    private void chargerVoyage(TypeVoyage type, String numero) {
        CommandeRechercherVoyage c = new CommandeRechercherVoyage(controleurVoyage, type, numero);
        if (!executer(c)) return;
        InfosVoyage v = c.getResultat();
        vType.setSelectedItem(type);
        vNumero.setText(v.numero());
        vExploitant.setText(v.codeExploitant());
        vVehicule.setText(v.codeVehicule());
        vLieux.setText(String.join("-", v.codesLieux()));
        vDepart.setText(v.dateHeureDepart().format(Ui.DATE_HEURE));
        vArrivee.setText(v.dateHeureArrivee().format(Ui.DATE_HEURE));
        voyageSelectionne = v.numero();
        Ui.succes(statut, "Voyage " + v.numero() + " charge.");
    }

    private InfosVoyage lireVoyage() {
        List<String> codes = new ArrayList<>();
        for (String c : vLieux.getText().split("-")) if (!c.isBlank()) codes.add(c.trim().toUpperCase());
        return new InfosVoyage(vNumero.getText().trim().toUpperCase(), vExploitant.getText().trim().toUpperCase(),
                vVehicule.getText().trim().toUpperCase(), codes,
                LocalDateTime.parse(vDepart.getText().trim(), Ui.DATE_HEURE),
                LocalDateTime.parse(vArrivee.getText().trim(), Ui.DATE_HEURE));
    }

    // ------------------------------------------------------------ Lieux

    private JPanel ongletLieux() {
        tableLieux.getSelectionModel().addListSelectionListener(e -> {
            int i = tableLieux.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0) return;
            chargerLieu(TypeLieu.valueOf((String) lieux.getValueAt(i, 0)), (String) lieux.getValueAt(i, 1));
        });
        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Creer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        rechercher.addActionListener(e -> chargerLieu((TypeLieu) lType.getSelectedItem(), lCode.getText().trim().toUpperCase()));
        creer.addActionListener(e -> executer(new CommandeCreerLieu(controleurLieu, (TypeLieu) lType.getSelectedItem(),
                lireLieu()), "Lieu cree."));
        modifier.addActionListener(e -> {
            if (lieuSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un lieu."); return; }
            executer(new CommandeModifierLieu(controleurLieu, (TypeLieu) lType.getSelectedItem(), lieuSelectionne,
                    lireLieu()), "Lieu modifie.");
        });
        supprimer.addActionListener(e -> executer(new CommandeSupprimerLieu(controleurLieu,
                (TypeLieu) lType.getSelectedItem(), lCode.getText().trim().toUpperCase()), "Lieu supprime."));

        Ui.Formulaire f = new Ui.Formulaire("Lieu")
                .champ("Type", lType).champ("Code", lCode).champ("Ville", lVille)
                .boutons(rechercher, creer, modifier, supprimer).fin();
        return deuxColonnes(Ui.defilement(tableLieux, "Lieux"), f);
    }

    private void chargerLieu(TypeLieu type, String code) {
        CommandeRechercherLieu c = new CommandeRechercherLieu(controleurLieu, type, code);
        if (!executer(c)) return;
        lType.setSelectedItem(type);
        lCode.setText(c.getResultat().code());
        lVille.setText(c.getResultat().ville());
        lieuSelectionne = c.getResultat().code();
    }

    private InfosLieu lireLieu() {
        return new InfosLieu(lCode.getText().trim().toUpperCase(), lVille.getText().trim());
    }

    // ------------------------------------------------------------ Exploitants

    private JPanel ongletExploitants() {
        tableExploitants.getSelectionModel().addListSelectionListener(e -> {
            int i = tableExploitants.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0) return;
            chargerExploitant(TypeExploitant.valueOf((String) exploitants.getValueAt(i, 0)),
                    (String) exploitants.getValueAt(i, 1));
        });
        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Creer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        JButton tarif = Ui.bouton("Assigner ce tarif", false);
        rechercher.addActionListener(e -> chargerExploitant((TypeExploitant) eType.getSelectedItem(),
                eCode.getText().trim().toUpperCase()));
        creer.addActionListener(e -> {
            try {
                executer(new CommandeCreerExploitant(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        lireExploitant()), "Exploitant cree.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        modifier.addActionListener(e -> {
            if (exploitantSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un exploitant."); return; }
            try {
                executer(new CommandeModifierExploitant(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        exploitantSelectionne, lireExploitant()), "Exploitant modifie.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        tarif.addActionListener(e -> {
            try {
                executer(new CommandeAssignerPleinTarif(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        eCode.getText().trim().toUpperCase(), Double.parseDouble(eTarif.getText().trim().replace(',', '.'))),
                        "Plein tarif assigne.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        supprimer.addActionListener(e -> executer(new CommandeSupprimerExploitant(controleurExploitant,
                (TypeExploitant) eType.getSelectedItem(), eCode.getText().trim().toUpperCase()), "Exploitant supprime."));

        Ui.Formulaire f = new Ui.Formulaire("Exploitant")
                .champ("Type", eType).champ("Code", eCode).champ("Nom", eNom).champ("Plein tarif ($)", eTarif)
                .boutons(rechercher, creer, modifier, supprimer, tarif).fin();
        return deuxColonnes(Ui.defilement(tableExploitants, "Exploitants"), f);
    }

    private void chargerExploitant(TypeExploitant type, String code) {
        CommandeRechercherExploitant c = new CommandeRechercherExploitant(controleurExploitant, type, code);
        if (!executer(c)) return;
        eType.setSelectedItem(type);
        eCode.setText(c.getResultat().code());
        eNom.setText(c.getResultat().nom());
        eTarif.setText(String.format("%.2f", c.getResultat().pleinTarif()).replace(',', '.'));
        exploitantSelectionne = c.getResultat().code();
    }

    private InfosExploitant lireExploitant() {
        return new InfosExploitant(eCode.getText().trim().toUpperCase(), eNom.getText().trim(),
                Double.parseDouble(eTarif.getText().trim().replace(',', '.')));
    }

    // ------------------------------------------------------------ Sections

    private JPanel ongletSections() {
        JButton charger = Ui.bouton("Charger", false);
        JButton ajouter = Ui.bouton("Ajouter", false);
        JButton retirer = Ui.bouton("Retirer", false);
        JButton appliquer = Ui.bouton("Appliquer", true);
        charger.addActionListener(e -> {
            sections.setRowCount(0);
            for (InfosSection s : controleurSection.consulterSections(sVehicule.getText().trim().toUpperCase())) {
                sections.addRow(new Object[]{s.typeSection(), s.disposition(), s.nombrePlaces(),
                        Math.round(s.pourcentagePleinTarif() * 100), s.capaciteMaxParCabine()});
            }
            Ui.succes(statut, sections.getRowCount() + " section(s) chargee(s). Modifiez les cellules, puis appliquez.");
        });
        ajouter.addActionListener(e -> sections.addRow(new Object[]{"E", "MOYEN", 100, 50, 0}));
        retirer.addActionListener(e -> {
            int i = tableSections.getSelectedRow();
            if (i >= 0) sections.removeRow(i);
        });
        appliquer.addActionListener(e -> {
            if (tableSections.isEditing()) tableSections.getCellEditor().stopCellEditing();
            List<InfosSection> liste = new ArrayList<>();
            try {
                for (int i = 0; i < sections.getRowCount(); i++) {
                    liste.add(new InfosSection(sections.getValueAt(i, 0).toString().trim().toUpperCase(),
                            sections.getValueAt(i, 1).toString().trim().toUpperCase(),
                            Integer.parseInt(sections.getValueAt(i, 2).toString().trim()),
                            Double.parseDouble(sections.getValueAt(i, 3).toString().trim()) / 100,
                            Integer.parseInt(sections.getValueAt(i, 4).toString().trim())));
                }
            } catch (NumberFormatException ex) {
                Ui.erreur(statut, "Places, pourcentage et capacite doivent etre des nombres.");
                return;
            }
            executer(new CommandeConfigurerSections(controleurSection, sVehicule.getText().trim().toUpperCase(), liste),
                    "Sections configurees.");
        });

        Ui.Formulaire f = new Ui.Formulaire("Vehicule")
                .champ("Code du vehicule", sVehicule)
                .boutons(charger, ajouter, retirer, appliquer).fin();
        JLabel aide = new JLabel("<html>Capacite par cabine : 0 pour les sieges. Disposition : AUCUNE pour les cabines.</html>");
        aide.setForeground(new Color(0x55606E));
        aide.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
        JPanel gauche = new JPanel(new BorderLayout());
        gauche.add(Ui.defilement(tableSections, "Sections"), BorderLayout.CENTER);
        gauche.add(aide, BorderLayout.SOUTH);
        return deuxColonnes(gauche, f);
    }

    // ------------------------------------------------------------ Consultation

    private JPanel ongletConsultation() {
        JList<String> liste = new JList<>(consultation);
        liste.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        liste.setFixedCellHeight(24);
        JButton parLieu = Ui.bouton("Consulter", true);
        JButton parExploitant = Ui.bouton("Consulter", true);
        parLieu.addActionListener(e -> {
            CommandeConsulterVoyagesParLieu c = new CommandeConsulterVoyagesParLieu(controleurConsultation,
                    (TypeLieu) cTypeLieu.getSelectedItem(), cCodeLieu.getText().trim().toUpperCase());
            if (executer(c)) afficherConsultation(c.getResultat());
        });
        parExploitant.addActionListener(e -> {
            CommandeConsulterVoyagesParExploitant c = new CommandeConsulterVoyagesParExploitant(controleurConsultation,
                    (TypeExploitant) cTypeExploitant.getSelectedItem(), cCodeExploitant.getText().trim().toUpperCase());
            if (executer(c)) afficherConsultation(c.getResultat());
        });

        JPanel formulaires = new JPanel(new GridLayout(2, 1, 0, 8));
        formulaires.add(new Ui.Formulaire("Par lieu").champ("Type de lieu", cTypeLieu).champ("Code", cCodeLieu)
                .boutons(parLieu).fin());
        formulaires.add(new Ui.Formulaire("Par exploitant").champ("Type", cTypeExploitant).champ("Code", cCodeExploitant)
                .boutons(parExploitant).fin());
        return deuxColonnes(Ui.defilement(liste, "Resultat"), formulaires);
    }

    private void afficherConsultation(List<String> lignes) {
        consultation.clear();
        lignes.forEach(consultation::addElement);
        Ui.succes(statut, lignes.size() + " voyage(s).");
    }
}
