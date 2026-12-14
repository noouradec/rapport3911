package ui;

import commandes.*;
import controleurs.*;
import domaine.exploitants.TypeExploitant;
import domaine.localisation.TypeLieu;
import domaine.voyages.TypeVoyage;
import generique.execution.Commande;
import generique.execution.CommandeAnnulable;
import generique.execution.InvokerCommandes;
import domaine.exploitants.Exploitant;
import domaine.localisation.LieuTransport;
import domaine.reservations.ServiceDisponibilite;
import domaine.voyages.DatabaseSystemVoyage;
import domaine.voyages.Voyage;
import ui.affichage.VisiteurAdmin;
import generique.observation.Observer;
import java.time.LocalDateTime;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Vue de l'administrateur (client du patron Commande et observateur concret).
 * Toutes les actions passent par une commande executee par InvokerCommandes 
 * le bouton Annuler appelle invoker.undo(). Chaque fenetre administrateur a
 * son propre historique.
 */
public class VueAdministrateur extends JFrame implements Observer {

    private final DatabaseSystemVoyage subject;
    private final InvokerCommandes invoker = new InvokerCommandes();
    private final ControleurLieu controleurLieu;
    private final ControleurExploitant controleurExploitant;
    private final ControleurVoyage controleurVoyage;
    private final ControleurSection controleurSection;
    private final ControleurConsultation controleurConsultation;
    private final ServiceDisponibilite disponibilite;

    private final JLabel statut = Ui.barreStatut();
    private final JButton annuler = Ui.bouton("Annuler la dernière opération", false);

    // Voyages
    private final DefaultListModel<String> voyages = new DefaultListModel<>();
    private final JList<String> listeVoyages = Ui.listeAvecInfobulle(voyages);
    private final JComboBox<TypeVoyage> vType = new JComboBox<>(TypeVoyage.values());
    private final JTextField vNumero = new JTextField(10);
    private final JComboBox<String> vExploitant = new JComboBox<>();
    private final JComboBox<String> vVehicule = new JComboBox<>();
    private final JTextField vLieux = new JTextField(14);
    private final JSpinner vDepart = Ui.champDateHeure();
    private final JSpinner vArrivee = Ui.champDateHeure();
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

    // Vehicules et sections
    private static final String[] GENRES = {"Avion (vols)", "Train (trajets)", "Navire (croisières)"};
    private static final String[] DISPOSITIONS_SIEGES = {"ETROIT", "CONFORT", "MOYEN", "LARGE"};
    private final JComboBox<String> sVehicule = new JComboBox<>();
    private final JComboBox<String> sGenre = new JComboBox<>(GENRES);
    private final JComboBox<String> sType = new JComboBox<>();
    private final JComboBox<String> sDisposition = new JComboBox<>();
    private final JSpinner sPlaces = new JSpinner(new SpinnerNumberModel(100, 1, 1000, 1));
    private final JSpinner sPourcentage = new JSpinner(new SpinnerNumberModel(50, 1, 100, 5));
    private final JSpinner sCapacite = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
    private boolean majListes = false;
    private final DefaultTableModel sections = Ui.modele("Classe", "Disposition", "Places", "% du plein tarif",
            "Pers. par cabine");
    private final JTable tableSections = Ui.table(sections,
            "Aucune section : décrivez-en une dans le formulaire à droite, puis Ajouter.");

    // Consultation
    private final JComboBox<TypeLieu> cTypeLieu = new JComboBox<>(TypeLieu.values());
    private final JTextField cCodeLieu = new JTextField(8);
    private final JComboBox<TypeExploitant> cTypeExploitant = new JComboBox<>(TypeExploitant.values());
    private final JTextField cCodeExploitant = new JTextField(8);
    private final DefaultListModel<String> consultation = new DefaultListModel<>();

    public VueAdministrateur(Systeme systeme, int numero) {
        super("Administrateur " + numero);
        this.subject = systeme.getSujet();
        this.controleurLieu = new ControleurLieu(systeme);
        this.controleurExploitant = new ControleurExploitant(systeme);
        this.controleurVoyage = new ControleurVoyage(systeme);
        this.controleurSection = new ControleurSection(systeme);
        this.controleurConsultation = new ControleurConsultation(systeme);
        this.disponibilite = new ServiceDisponibilite(systeme.getReservations());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Voyages", ongletVoyages());
        onglets.addTab("Lieux", ongletLieux());
        onglets.addTab("Exploitants", ongletExploitants());
        onglets.addTab("Véhicules", ongletSections());
        onglets.addTab("Consultation", ongletConsultation());
        onglets.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        annuler.addActionListener(e -> {
            try {
                invoker.undo();
                Ui.succes(statut, "Dernière opération annulée.");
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
        Ui.tailleSelonEcran(this, 1180, 740);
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

    // observer

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::rafraichir);
    }

    private void rafraichir() {
        consulterVoyages();
        List<String[]> lignesLieux = new ArrayList<>();
        for (LieuTransport l : controleurLieu.listerLieux()) {
            lignesLieux.add(new String[]{l.getType().name(), l.getCode(), l.getVille()});
        }
        remplir(lieux, tableLieux, lignesLieux, 1);
        List<String[]> lignesExploitants = new ArrayList<>();
        List<String> codesExploitants = new ArrayList<>();
        for (Exploitant e : controleurExploitant.listerExploitants()) {
            lignesExploitants.add(new String[]{e.getType().name(), e.getCode(), e.getNom(),
                    String.format("%.2f $", e.getPleinTarif())});
            codesExploitants.add(e.getCode());
        }
        remplir(exploitants, tableExploitants, lignesExploitants, 1);
        majListes = true;
        Ui.remplirListe(vExploitant, codesExploitants);
        Ui.remplirListe(vVehicule, controleurSection.listerVehicules());
        Ui.remplirListe(sVehicule, controleurSection.listerVehicules());
        majListes = false;
    }

    /** Pull (patron Observateur) : relit l'état du sujet et l'affiche avec VisiteurAdmin (patron Visiteur). */
    public void consulterVoyages() {
        String choisi = listeVoyages.getSelectedValue();
        voyages.clear();
        lignesAdmin(subject.getState().tous()).forEach(voyages::addElement);
        if (choisi != null) listeVoyages.setSelectedValue(choisi, false);
    }

    /** Une ligne par voyage : genre et numéro (pour la sélection), puis la ligne produite par VisiteurAdmin. */
    private List<String> lignesAdmin(List<Voyage> liste) {
        VisiteurAdmin visiteur = new VisiteurAdmin(disponibilite, LocalDateTime.now());
        subject.getState().accepter(visiteur);   // le catalogue passe le visiteur à chacun de ses voyages
        List<String> res = new ArrayList<>();
        for (int i = 0; i < liste.size(); i++) {
            Voyage v = liste.get(i);
            res.add(String.format("%-10s %-6s %s", v.getType(), v.getNumero(), visiteur.getLignes().get(i)));
        }
        return res;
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

    /**
     * Liste à gauche, formulaire à droite, séparés par une barre déplaçable :
     * l'espace gagné en agrandissant la fenêtre va à la liste, qui défile au besoin.
     */
    private static JPanel deuxColonnes(Component gauche, JComponent droite) {
        JScrollPane d = Ui.defilementVertical(droite);
        d.setPreferredSize(new Dimension(350, 0));
        d.setMinimumSize(new Dimension(320, 0));          // en dessous, les champs du formulaire sont coupés
        gauche.setPreferredSize(new Dimension(300, 0));   // la liste prend le reste de la largeur
        gauche.setMinimumSize(new Dimension(200, 0));
        JSplitPane separation = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, d);
        separation.setResizeWeight(1.0);
        separation.setContinuousLayout(true);
        separation.setBorder(null);
        separation.setDividerSize(8);
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(separation, BorderLayout.CENTER);
        return p;
    }


    private JPanel ongletVoyages() {
        listeVoyages.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        listeVoyages.setFixedCellHeight(24);
        listeVoyages.addListSelectionListener(e -> {
            String l = listeVoyages.getSelectedValue();
            if (e.getValueIsAdjusting() || l == null) return;
            String[] mots = l.trim().split("\\s+");
            chargerVoyage(TypeVoyage.valueOf(mots[0]), mots[1]);
        });
        vLieux.setToolTipText("Codes des lieux séparés par des tirets, de l'origine à la destination (ex. YUL-YYZ)");
        vDepart.setToolTipText("AAAA-MM-JJ HH:MM : tapez ou utilisez les flèches");
        vArrivee.setToolTipText("AAAA-MM-JJ HH:MM : tapez ou utilisez les flèches");

        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Créer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        rechercher.addActionListener(e -> chargerVoyage((TypeVoyage) vType.getSelectedItem(), vNumero.getText().trim()));
        creer.addActionListener(e -> {
            try {
                executer(new CommandeCreerVoyage(controleurVoyage, (TypeVoyage) vType.getSelectedItem(), lireVoyage()),
                        "Voyage créé.");
            } catch (IllegalArgumentException ex) { Ui.erreur(statut, ex.getMessage()); }
        });
        modifier.addActionListener(e -> {
            if (voyageSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un voyage."); return; }
            try {
                executer(new CommandeModifierVoyage(controleurVoyage, (TypeVoyage) vType.getSelectedItem(),
                        voyageSelectionne, lireVoyage()), "Voyage modifié.");
            } catch (IllegalArgumentException ex) { Ui.erreur(statut, ex.getMessage()); }
        });
        supprimer.addActionListener(e -> {
            String num = vNumero.getText().trim().toUpperCase();
            if (num.isEmpty()) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un voyage."); return; }
            if (!Ui.confirmerSuppression(this, "le voyage <b>" + vType.getSelectedItem() + " " + num + "</b>")) return;
            executer(new CommandeSupprimerVoyage(controleurVoyage, (TypeVoyage) vType.getSelectedItem(), num),
                    "Voyage supprimé.");
        });

        Ui.Formulaire f = new Ui.Formulaire("Voyage")
                .champ("Type", vType).champ("Numéro", vNumero).champ("Exploitant", vExploitant)
                .champ("Véhicule", vVehicule).aide("Nouveau véhicule : onglet Véhicules.")
                .champ("Parcours", vLieux).aide("Codes des lieux dans l'ordre, séparés par -<br>ex. YUL-YYZ ou MTL-OTT-QBC")
                .champ("Date de départ", vDepart).champ("Date d'arrivée", vArrivee)
                .aide("Format AAAA-MM-JJ HH:MM (flèches pour ajuster)")
                .boutons(rechercher, creer, modifier, supprimer).fin();
        return deuxColonnes(Ui.defilement(listeVoyages, "Tous les voyages (sections : réservées / places)"), f);
    }

    private void chargerVoyage(TypeVoyage type, String numero) {
        CommandeRechercherVoyage c = new CommandeRechercherVoyage(controleurVoyage, type, numero);
        if (!executer(c)) return;
        InfosVoyage v = c.getResultat();
        vType.setSelectedItem(type);
        vNumero.setText(v.numero());
        vExploitant.setSelectedItem(v.codeExploitant());
        vVehicule.setSelectedItem(v.codeVehicule());
        vLieux.setText(String.join("-", v.codesLieux()));
        Ui.ecrireDateHeure(vDepart, v.dateHeureDepart());
        Ui.ecrireDateHeure(vArrivee, v.dateHeureArrivee());
        voyageSelectionne = v.numero();
        Ui.succes(statut, "Voyage " + v.numero() + " chargé.");
    }

    private InfosVoyage lireVoyage() {
        List<String> codes = new ArrayList<>();
        for (String c : vLieux.getText().split("-")) if (!c.isBlank()) codes.add(c.trim().toUpperCase());
        return new InfosVoyage(vNumero.getText().trim().toUpperCase(), texte(vExploitant), texte(vVehicule), codes,
                Ui.lireDateHeure(vDepart), Ui.lireDateHeure(vArrivee));
    }

    private static String texte(JComboBox<String> liste) {
        Object o = liste.isEditable() ? liste.getEditor().getItem() : liste.getSelectedItem();
        return o == null ? "" : o.toString().trim().toUpperCase();
    }

    

    private JPanel ongletLieux() {
        tableLieux.getSelectionModel().addListSelectionListener(e -> {
            int i = tableLieux.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0) return;
            chargerLieu(TypeLieu.valueOf((String) lieux.getValueAt(i, 0)), (String) lieux.getValueAt(i, 1));
        });
        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Créer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        rechercher.addActionListener(e -> chargerLieu((TypeLieu) lType.getSelectedItem(), lCode.getText().trim().toUpperCase()));
        creer.addActionListener(e -> executer(new CommandeCreerLieu(controleurLieu, (TypeLieu) lType.getSelectedItem(),
                lireLieu()), "Lieu créé."));
        modifier.addActionListener(e -> {
            if (lieuSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un lieu."); return; }
            executer(new CommandeModifierLieu(controleurLieu, (TypeLieu) lType.getSelectedItem(), lieuSelectionne,
                    lireLieu()), "Lieu modifié.");
        });
        supprimer.addActionListener(e -> {
            String code = lCode.getText().trim().toUpperCase();
            if (code.isEmpty()) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un lieu."); return; }
            if (!Ui.confirmerSuppression(this, "le lieu <b>" + code + "</b> (" + lType.getSelectedItem() + ")")) return;
            executer(new CommandeSupprimerLieu(controleurLieu, (TypeLieu) lType.getSelectedItem(), code), "Lieu supprimé.");
        });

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


    private JPanel ongletExploitants() {
        tableExploitants.getSelectionModel().addListSelectionListener(e -> {
            int i = tableExploitants.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0) return;
            chargerExploitant(TypeExploitant.valueOf((String) exploitants.getValueAt(i, 0)),
                    (String) exploitants.getValueAt(i, 1));
        });
        JButton rechercher = Ui.bouton("Rechercher", false);
        JButton creer = Ui.bouton("Créer", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton supprimer = Ui.bouton("Supprimer", false);
        JButton tarif = Ui.bouton("Assigner ce tarif", false);
        rechercher.addActionListener(e -> chargerExploitant((TypeExploitant) eType.getSelectedItem(),
                eCode.getText().trim().toUpperCase()));
        creer.addActionListener(e -> {
            try {
                executer(new CommandeCreerExploitant(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        lireExploitant()), "Exploitant créé.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        modifier.addActionListener(e -> {
            if (exploitantSelectionne == null) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un exploitant."); return; }
            try {
                executer(new CommandeModifierExploitant(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        exploitantSelectionne, lireExploitant()), "Exploitant modifié.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        tarif.addActionListener(e -> {
            try {
                executer(new CommandeAssignerPleinTarif(controleurExploitant, (TypeExploitant) eType.getSelectedItem(),
                        eCode.getText().trim().toUpperCase(), Double.parseDouble(eTarif.getText().trim().replace(',', '.'))),
                        "Plein tarif assigné.");
            } catch (NumberFormatException ex) { Ui.erreur(statut, "Plein tarif invalide."); }
        });
        supprimer.addActionListener(e -> {
            String code = eCode.getText().trim().toUpperCase();
            if (code.isEmpty()) { Ui.erreur(statut, "Recherchez ou choisissez d'abord un exploitant."); return; }
            if (!Ui.confirmerSuppression(this, "l'exploitant <b>" + code + "</b>")) return;
            executer(new CommandeSupprimerExploitant(controleurExploitant, (TypeExploitant) eType.getSelectedItem(), code),
                    "Exploitant supprimé.");
        });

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

    private JPanel ongletSections() {
        sVehicule.setEditable(true);
        sVehicule.setToolTipText("Choisissez un véhicule existant ou tapez le code d'un nouveau");
        JButton nouveau = Ui.bouton("Nouveau véhicule", false);
        JButton enregistrer = Ui.bouton("Enregistrer", true);
        JButton ajouter = Ui.bouton("Ajouter", true);
        JButton modifier = Ui.bouton("Modifier", false);
        JButton retirer = Ui.bouton("Retirer la section choisie", false);
        ajouter.setToolTipText("Ajoute la section décrite ci-dessus au tableau");
        modifier.setToolTipText("Remplace la section choisie dans le tableau par celle décrite ci-dessus");

        sVehicule.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED && !majListes) chargerSections();
        });
        sGenre.addActionListener(e -> { if (!majListes) changerGenre(true); });
        changerGenre(false);
        tableSections.getSelectionModel().addListSelectionListener(e -> {
            int i = tableSections.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) afficherSection(i);
        });

        nouveau.addActionListener(e -> {
            majListes = true;
            sVehicule.setSelectedItem(null);
            sVehicule.getEditor().setItem("");
            majListes = false;
            sections.setRowCount(0);
            sVehicule.getEditor().getEditorComponent().requestFocusInWindow();
            Ui.succes(statut, "Tapez le code du nouveau véhicule, choisissez son usage, ajoutez ses sections, puis enregistrez.");
        });
        ajouter.addActionListener(e -> {
            Object[] ligne = lireSection(-1);
            if (ligne == null) return;
            sections.addRow(ligne);
            int r = sections.getRowCount() - 1;
            tableSections.setRowSelectionInterval(r, r);
            Ui.succes(statut, "Section " + Ui.codeDe(ligne[0]) + " ajoutée. Enregistrez le véhicule pour valider.");
        });
        modifier.addActionListener(e -> {
            int i = tableSections.getSelectedRow();
            if (i < 0) { Ui.erreur(statut, "Choisissez d'abord une section dans le tableau."); return; }
            Object[] ligne = lireSection(i);
            if (ligne == null) return;
            for (int c = 0; c < ligne.length; c++) sections.setValueAt(ligne[c], i, c);
            Ui.succes(statut, "Section " + Ui.codeDe(ligne[0]) + " modifiée. Enregistrez le véhicule pour valider.");
        });
        retirer.addActionListener(e -> {
            int i = tableSections.getSelectedRow();
            if (i < 0) { Ui.erreur(statut, "Choisissez d'abord une section dans le tableau."); return; }
            if (!Ui.confirmerSuppression(this, "la section <b>" + sections.getValueAt(i, 0) + "</b>")) return;
            sections.removeRow(i);
            Ui.succes(statut, "Section retirée. Enregistrez le véhicule pour valider.");
        });
        enregistrer.addActionListener(e -> {
            String code = texte(sVehicule);
            if (!code.matches("[A-Z0-9]{2,10}")) {
                Ui.erreur(statut, "Code du véhicule invalide : 2 à 10 lettres ou chiffres, sans espace.");
                return;
            }
            if (sections.getRowCount() == 0) { Ui.erreur(statut, "Ajoutez au moins une section."); return; }
            List<InfosSection> liste = new ArrayList<>();
            for (int i = 0; i < sections.getRowCount(); i++) {
                Object cap = sections.getValueAt(i, 4);
                liste.add(new InfosSection(Ui.codeDe(sections.getValueAt(i, 0)), sections.getValueAt(i, 1).toString(),
                        (Integer) sections.getValueAt(i, 2), ((Integer) sections.getValueAt(i, 3)) / 100.0,
                        cap instanceof Integer n ? n : 0));
            }
            executer(new CommandeConfigurerSections(controleurSection, genre(), code, liste), "Véhicule " + code + " enregistré.");
        });

        Ui.Formulaire vehicule = new Ui.Formulaire("Véhicule")
                .champ("Code", sVehicule)
                .aide("Choisissez un véhicule existant ou tapez un nouveau code.")
                .champ("Utilisé pour", sGenre)
                .boutons(nouveau, enregistrer);
        Ui.Formulaire section = new Ui.Formulaire("Section")
                .champ("Classe", sType)
                .champ("Disposition", sDisposition)
                .champ("Places / cabines", sPlaces)
                .champ("% du plein tarif", sPourcentage)
                .champ("Pers. par cabine", sCapacite)
                .boutons(ajouter, modifier)
                .boutons(retirer);
        JPanel pile = new JPanel();
        pile.setLayout(new BoxLayout(pile, BoxLayout.Y_AXIS));
        pile.add(vehicule);
        pile.add(Box.createVerticalStrut(8));
        pile.add(section);

        JLabel aide = new JLabel("<html>1. Choisissez un véhicule ou cliquez sur « Nouveau véhicule ».&nbsp;&nbsp;"
                + "2. Décrivez chaque section dans le formulaire, puis Ajouter.&nbsp;&nbsp;"
                + "3. Enregistrez le véhicule.<br>Cliquez sur une section du tableau pour la modifier ou la retirer.</html>");
        aide.setForeground(new Color(0x55606E));
        aide.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
        JPanel gauche = new JPanel(new BorderLayout());
        gauche.add(Ui.defilement(tableSections, "Sections du véhicule"), BorderLayout.CENTER);
        gauche.add(aide, BorderLayout.SOUTH);
        return deuxColonnes(gauche, pile);
    }

    private TypeVoyage genre() {
        return TypeVoyage.values()[sGenre.getSelectedIndex()];
    }

    /** Adapte les choix du formulaire au genre de vehicule (avion, train, navire). */
    private void changerGenre(boolean viderTableau) {
        if (viderTableau && sections.getRowCount() > 0) {
            sections.setRowCount(0);
            Ui.succes(statut, "Usage changé : les sections du tableau ont été retirées (rien n'est enregistré).");
        }
        boolean navire = genre() == TypeVoyage.ITINERAIRE;
        sType.removeAllItems();
        for (String s : Ui.sectionsPour(genre())) sType.addItem(s);
        sDisposition.removeAllItems();
        for (String d : navire ? new String[]{"AUCUNE"} : DISPOSITIONS_SIEGES) sDisposition.addItem(d);
        sDisposition.setEnabled(!navire);
        sDisposition.setToolTipText(navire ? "Pas de disposition de sièges pour des cabines" : null);
        sCapacite.setEnabled(navire);
        sPlaces.setToolTipText(navire ? "Nombre de cabines de cette section" : "Nombre de sièges de cette section");
        sCapacite.setToolTipText(navire ? null : "Seulement pour les cabines d'un navire");
    }

    /** Lit le formulaire de section et le verifie. ignorer = ligne en cours de modification (-1 si aucune). */
    private Object[] lireSection(int ignorer) {
        try {
            sPlaces.commitEdit();
            sPourcentage.commitEdit();
            sCapacite.commitEdit();
        } catch (java.text.ParseException ex) {
            Ui.erreur(statut, "Places, pourcentage et capacité doivent être des nombres entiers.");
            return null;
        }
        String classe = (String) sType.getSelectedItem();
        String code = Ui.codeDe(classe);
        for (int i = 0; i < sections.getRowCount(); i++) {
            if (i != ignorer && Ui.codeDe(sections.getValueAt(i, 0)).equals(code)) {
                Ui.erreur(statut, "La section " + code + " existe déjà : choisissez-la dans le tableau pour la modifier.");
                return null;
            }
        }
        boolean navire = genre() == TypeVoyage.ITINERAIRE;
        return new Object[]{classe, sDisposition.getSelectedItem(), sPlaces.getValue(), sPourcentage.getValue(),
                navire ? sCapacite.getValue() : "-"};
    }

    private void afficherSection(int i) {
        sType.setSelectedItem(sections.getValueAt(i, 0));
        sDisposition.setSelectedItem(sections.getValueAt(i, 1));
        sPlaces.setValue(sections.getValueAt(i, 2));
        sPourcentage.setValue(sections.getValueAt(i, 3));
        if (sections.getValueAt(i, 4) instanceof Integer n) sCapacite.setValue(n);
    }

    private void chargerSections() {
        String code = texte(sVehicule);
        sections.setRowCount(0);
        if (code.isEmpty()) return;
        List<InfosSection> liste = controleurSection.consulterSections(code);
        if (liste.isEmpty()) {
            Ui.succes(statut, "Nouveau véhicule " + code + " : choisissez son usage, ajoutez ses sections, puis enregistrez.");
            return;
        }
        // usage du vehicule : celui des voyages qui l'utilisent, sinon deduit des sections
        TypeVoyage g = controleurSection.genreDe(code);
        majListes = true;
        sGenre.setSelectedIndex(g.ordinal());
        majListes = false;
        changerGenre(false);
        for (InfosSection s : liste) {
            String classe = s.typeSection();
            for (String l : Ui.sectionsPour(g)) if (Ui.codeDe(l).equals(s.typeSection())) classe = l;
            sections.addRow(new Object[]{classe, s.disposition(), s.nombrePlaces(),
                    (int) Math.round(s.pourcentagePleinTarif() * 100),
                    g == TypeVoyage.ITINERAIRE ? s.capaciteMaxParCabine() : "-"});
        }
        Ui.succes(statut, "Véhicule " + code + " : " + sections.getRowCount() + " section(s).");
    }


    private JPanel ongletConsultation() {
        JList<String> liste = Ui.listeAvecInfobulle(consultation);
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
        return deuxColonnes(Ui.defilement(liste, "Résultat"), formulaires);
    }

    private void afficherConsultation(List<Voyage> resultat) {
        consultation.clear();
        VisiteurAdmin visiteur = new VisiteurAdmin(disponibilite, LocalDateTime.now());
        for (Voyage v : resultat) v.accepter(visiteur);
        visiteur.getLignes().forEach(consultation::addElement);
        Ui.succes(statut, resultat.size() + " voyage(s).");
    }
}
