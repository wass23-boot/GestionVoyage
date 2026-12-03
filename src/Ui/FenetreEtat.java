/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ui;

import java.awt.*;
import java.awt.print.PrinterException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import metier.AgenceVoyage;
import modele.Voyage;

public class FenetreEtat extends JDialog {

    private AgenceVoyage agence;
    private JComboBox<String> cmbDest = new JComboBox<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblStats = new JLabel();

    public FenetreEtat(JFrame parent, AgenceVoyage agence) {
        super(parent, "État de sortie", true);
        this.agence = agence;
        setSize(850, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        add(Style.entete("État : voyages par destination",
                "Liste, nombre par type et prix total"), BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setBackground(Style.FOND);
        centre.setBorder(new EmptyBorder(16, 24, 16, 24));

        // Choix de la destination (liste construite à partir de la base)
        Set<String> destinations = new TreeSet<>();
        for (Voyage v : agence.consulter()) destinations.add(v.getDestination());
        cmbDest.addItem("Toutes");
        for (String d : destinations) cmbDest.addItem(d);
        cmbDest.setFont(Style.POLICE);
        cmbDest.addActionListener(e -> afficher());

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        haut.setBackground(Style.FOND);
        haut.add(Style.etiquette("Destination :"));
        haut.add(cmbDest);
        centre.add(haut, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Type", "Destination", "Départ", "Retour", "Prix (DA)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Style.table(table);
        centre.add(new JScrollPane(table), BorderLayout.CENTER);

        lblStats.setFont(Style.GRAS);
        lblStats.putClientProperty("role", "etiquette");
        centre.add(lblStats, BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);

        // Boutons Imprimer / Fermer
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bas.setBackground(Color.WHITE);
        JButton btnImprimer = Style.bouton("Imprimer", Style.BLEU);
        JButton btnFermer = Style.bouton("Fermer", Style.GRIS);
        btnImprimer.addActionListener(e -> imprimer());
        btnFermer.addActionListener(e -> dispose());
        bas.add(btnImprimer);
        bas.add(btnFermer);
        add(bas, BorderLayout.SOUTH);

        afficher();
        Style.rafraichir(this);
    }

    private void afficher() {
        String dest = (String) cmbDest.getSelectedItem();
        List<Voyage> liste = "Toutes".equals(dest)
                ? agence.consulter()
                : agence.FiltrerparDestination(dest);

        tableModel.setRowCount(0);
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        int avions = 0, bus = 0;
        double total = 0;
        for (Voyage v : liste) {
            if ("Avion".equals(v.getType())) avions++; else bus++;
            total += v.getPrix();
            tableModel.addRow(new Object[]{v.getId(), v.getType(), v.getDestination(),
                f.format(v.getDateDep()), f.format(v.getDateRet()), v.getPrix()});
        }
        double moyenne = liste.isEmpty() ? 0 : total / liste.size();
        lblStats.setText(String.format(
            "%d voyage(s) : %d avion(s), %d bus   |   Prix total : %,.0f DA   |   Prix moyen : %,.0f DA",
            liste.size(), avions, bus, total, moyenne));
    }

    private void imprimer() {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat("Voyages - " + cmbDest.getSelectedItem()),
                    new java.text.MessageFormat("Page {0}"));
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Impression impossible : " + e.getMessage());
        }
    }
}
