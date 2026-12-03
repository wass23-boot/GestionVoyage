/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ui;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import metier.AgenceVoyage;
import modele.Voyage;
import modele.VoyageAvion;
import modele.VoyageBus;

public class FenetrePrincipal extends JFrame {

    private AgenceVoyage agence = new AgenceVoyage("Agence Wass");

    private JTable tableVoyages;
    private DefaultTableModel tableModel;
    private JTextField txtRecherche = Style.champ();
    private JComboBox<String> cmbType = new JComboBox<>(new String[]{"Tous", "Avion", "Bus"});
    private JLabel lblNombre = new JLabel();

    public FenetrePrincipal() {
        setTitle("Gestion des voyages - " + agence.getNom());
                java.net.URL ic = getClass().getResource("/images/icone.png");
        if (ic != null) setIconImage(new ImageIcon(ic).getImage());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Style.FOND);
        setLayout(new BorderLayout());

        add(Style.entete("Gestion des voyages", "Agence : " + agence.getNom()), BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setBackground(Style.FOND);
        centre.setBorder(new EmptyBorder(16, 24, 16, 24));
        centre.add(construireRecherche(), BorderLayout.NORTH);
        centre.add(construireTableau(), BorderLayout.CENTER);
        centre.add(construireBoutons(), BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);

        charger(agence.consulter());
        Style.rafraichir(this);
    }

    // ---------- Barre de recherche et filtres ----------
    private JPanel construireRecherche() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setBackground(Style.FOND);

        txtRecherche.setPreferredSize(new Dimension(220, 36));
        txtRecherche.setToolTipText("Saisis un id ou une destination");

        JButton btnRechercher = Style.bouton("Rechercher (id)", Style.BLEU);
        JButton btnDestination = Style.bouton("Filtrer destination", Style.BLEU);
        JButton btnActualiser = Style.bouton("Actualiser", Style.GRIS);

        cmbType.setFont(Style.POLICE);
        cmbType.setPreferredSize(new Dimension(110, 36));

        btnRechercher.addActionListener(e -> rechercherParId());
        btnDestination.addActionListener(e -> charger(agence.FiltrerparDestination(txtRecherche.getText().trim())));
        btnActualiser.addActionListener(e -> {
            txtRecherche.setText("");
            cmbType.setSelectedIndex(0);
            charger(agence.consulter());
        });
        cmbType.addActionListener(e -> {
            String t = (String) cmbType.getSelectedItem();
            if ("Tous".equals(t)) charger(agence.consulter());
            else charger(agence.FiltrerparType(t));
        });
        
        JButton btnTheme = Style.bouton(Style.sombre ? "Mode clair" : "Mode sombre", Style.GRIS);
btnTheme.addActionListener(e -> {
    Style.basculer();
    btnTheme.setText(Style.sombre ? "Mode clair" : "Mode sombre");
    Style.rafraichir(this);
});
        p.add(txtRecherche);
        p.add(btnRechercher);
        p.add(btnDestination);
        p.add(Style.etiquette("Type :"));
        p.add(cmbType);
        p.add(btnActualiser);
        p.add(btnTheme);
        return p;
    }

    // ---------- Tableau ----------
    private JScrollPane construireTableau() {
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Type", "Destination", "Départ", "Retour", "Prix (DA)", "N° vol / Capacité"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tableVoyages = new JTable(tableModel);
        Style.table(tableVoyages);
        tableVoyages.getColumnModel().getColumn(0).setMaxWidth(60);

        JScrollPane sp = new JScrollPane(tableVoyages);
        sp.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ---------- Boutons du bas ----------
    private JPanel construireBoutons() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Style.FOND);

        lblNombre.setFont(Style.GRAS);
        lblNombre.setForeground(Style.GRIS);
        p.add(lblNombre, BorderLayout.WEST);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        droite.setBackground(Style.FOND);
        JButton btnAjouter = Style.bouton("Ajouter", Style.VERT);
        JButton btnModifier = Style.bouton("Modifier", Style.ORANGE);
        JButton btnSupprimer = Style.bouton("Supprimer", Style.ROUGE);
        JButton btnEtat = Style.bouton("État de sortie", Style.BLEU_FONCE);

        btnAjouter.addActionListener(e -> {
            new FenetreVoyage(this, agence, null).setVisible(true);
            charger(agence.consulter());
        });
        btnModifier.addActionListener(e -> modifierSelection());
        btnSupprimer.addActionListener(e -> supprimerSelection());
        btnEtat.addActionListener(e -> new FenetreEtat(this, agence).setVisible(true));

        droite.add(btnAjouter);
        droite.add(btnModifier);
        droite.add(btnSupprimer);
        droite.add(btnEtat);
        p.add(droite, BorderLayout.EAST);
        return p;
    }

    // ---------- Remplir le tableau ----------
    private void charger(List<Voyage> liste) {
        tableModel.setRowCount(0);
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        for (Voyage v : liste) {
            String detail;
            if (v instanceof VoyageAvion) detail = ((VoyageAvion) v).getNumVol();
            else detail = ((VoyageBus) v).getCapaciteBus() + " places";
            tableModel.addRow(new Object[]{
                v.getId(), v.getType(), v.getDestination(),
                f.format(v.getDateDep()), f.format(v.getDateRet()),
                v.getPrix(), detail
            });
        }
        lblNombre.setText(liste.size() + " voyage(s) affiché(s)");
    }

    // ---------- Actions ----------
    private void rechercherParId() {
        try {
            int id = Integer.parseInt(txtRecherche.getText().trim());
            Voyage v = agence.rechercher(id);
            if (v == null) JOptionPane.showMessageDialog(this, "Aucun voyage avec cet id.");
            else charger(Arrays.asList(v));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Saisis un id numérique.");
        }
    }

    private int idSelectionne() {
        int ligne = tableVoyages.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne d'abord un voyage dans le tableau.");
            return -1;
        }
        return (int) tableModel.getValueAt(ligne, 0);
    }

    private void modifierSelection() {
        int id = idSelectionne();
        if (id < 0) return;
        Voyage v = agence.rechercher(id);
        if (v != null) {
            new FenetreVoyage(this, agence, v).setVisible(true);
            charger(agence.consulter());
        }
    }

    private void supprimerSelection() {
        int id = idSelectionne();
        if (id < 0) return;
        int rep = JOptionPane.showConfirmDialog(this, "Supprimer le voyage n°" + id + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (rep == JOptionPane.YES_OPTION) {
            if (agence.Supprimer(id)) charger(agence.consulter());
            else JOptionPane.showMessageDialog(this, "La suppression a échoué.");
        }
    }

    // ---------- Point de départ de l'application ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetrePrincipal().setVisible(true));
    }
}
