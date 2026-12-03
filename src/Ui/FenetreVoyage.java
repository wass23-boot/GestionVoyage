/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ui;

import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import metier.AgenceVoyage;
import modele.Voyage;
import modele.VoyageAvion;
import modele.VoyageBus;

public class FenetreVoyage extends JDialog {

    private AgenceVoyage agence;
    private Voyage voyage;   // null = ajout, sinon = modification

    private JComboBox<String> cmbType = new JComboBox<>(new String[]{"Avion", "Bus"});
    private JTextField txtDest = Style.champ();
    private JTextField txtDep = Style.champ();
    private JTextField txtRet = Style.champ();
    private JTextField txtPrix = Style.champ();
    private JTextField txtVol = Style.champ();
    private JTextField txtCap = Style.champ();
    private JLabel lblVol = Style.etiquette("Numéro de vol");
    private JLabel lblCap = Style.etiquette("Capacité du bus");

    public FenetreVoyage(JFrame parent, AgenceVoyage agence, Voyage voyage) {
        super(parent, true);   // true = fenêtre modale (bloque la fenêtre principale)
        this.agence = agence;
        this.voyage = voyage;

        setTitle(voyage == null ? "Ajouter un voyage" : "Modifier le voyage");
        setLayout(new BorderLayout());
        add(Style.entete(voyage == null ? "Nouveau voyage" : "Modifier le voyage #" + voyage.getId(),
                "Les dates s'écrivent jj/mm/aaaa"), BorderLayout.NORTH);
        add(construireFormulaire(), BorderLayout.CENTER);
        add(construireBoutons(), BorderLayout.SOUTH);

        cmbType.addActionListener(e -> afficherChampsSpecifiques());
        if (voyage != null) remplirChamps();
        afficherChampsSpecifiques();

        pack();
        setMinimumSize(new Dimension(460, 0));
        setLocationRelativeTo(parent);
        Style.rafraichir(this);
    }

    private JPanel construireFormulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 24, 10, 24));
        cmbType.setFont(Style.POLICE);

        ligne(p, 0, Style.etiquette("Type de voyage"), cmbType);
        ligne(p, 1, Style.etiquette("Destination"), txtDest);
        ligne(p, 2, Style.etiquette("Date de départ"), txtDep);
        ligne(p, 3, Style.etiquette("Date de retour"), txtRet);
        ligne(p, 4, Style.etiquette("Prix (DA)"), txtPrix);
        ligne(p, 5, lblVol, txtVol);
        ligne(p, 6, lblCap, txtCap);
        return p;
    }

    // Place un libellé à gauche et un champ à droite sur la ligne y
    private void ligne(JPanel p, int y, JLabel libelle, JComponent champ) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.insets = new Insets(6, 0, 6, 12);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        p.add(libelle, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 0);
        champ.setPreferredSize(new Dimension(240, 36));
        p.add(champ, g);
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        p.setBackground(Color.WHITE);
        JButton btnAnnuler = Style.bouton("Annuler", Style.GRIS);
        JButton btnEnregistrer = Style.bouton("Enregistrer", Style.VERT);
        btnAnnuler.addActionListener(e -> dispose());
        btnEnregistrer.addActionListener(e -> enregistrer());
        p.add(btnAnnuler);
        p.add(btnEnregistrer);
        return p;
    }

    // Avion : montre numéro de vol. Bus : montre capacité.
    private void afficherChampsSpecifiques() {
        boolean avion = "Avion".equals(cmbType.getSelectedItem());
        lblVol.setVisible(avion);
        txtVol.setVisible(avion);
        lblCap.setVisible(!avion);
        txtCap.setVisible(!avion);
        revalidate();
        pack();
    }

    // Mode modification : pré-remplit le formulaire avec le voyage choisi
    private void remplirChamps() {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        cmbType.setSelectedItem(voyage.getType());
        cmbType.setEnabled(false);   // on ne change pas le type d'un voyage existant
        txtDest.setText(voyage.getDestination());
        txtDep.setText(f.format(voyage.getDateDep()));
        txtRet.setText(f.format(voyage.getDateRet()));
        txtPrix.setText(String.valueOf(voyage.getPrix()));
        if (voyage instanceof VoyageAvion) txtVol.setText(((VoyageAvion) voyage).getNumVol());
        else txtCap.setText(String.valueOf(((VoyageBus) voyage).getCapaciteBus()));
    }

    private void enregistrer() {
        try {
            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
            f.setLenient(false);   // refuse 31/02/2026
            String dest = txtDest.getText().trim();
            Date dd = f.parse(txtDep.getText().trim());
            Date dr = f.parse(txtRet.getText().trim());
            double prix = Double.parseDouble(txtPrix.getText().trim().replace(',', '.'));
            int id = (voyage == null) ? 0 : voyage.getId();

            Voyage v;
            if ("Avion".equals(cmbType.getSelectedItem())) {
                v = new VoyageAvion(id, dest, dd, dr, prix, txtVol.getText().trim());
            } else {
                v = new VoyageBus(id, dest, dd, dr, prix, Integer.parseInt(txtCap.getText().trim()));
            }

            boolean ok = (voyage == null) ? agence.Ajouter(v) : agence.Modifier(v);
            if (ok) dispose();
            else JOptionPane.showMessageDialog(this, "L'enregistrement a échoué (voir la console).");

        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Date invalide. Format attendu : jj/mm/aaaa.");
        } catch (NumberFormatException e) {   // à placer AVANT IllegalArgumentException
            JOptionPane.showMessageDialog(this, "Prix ou capacité invalide : saisis un nombre.");
        } catch (IllegalArgumentException e) {  // messages de AgenceVoyage.verifier()
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}