/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

/**
 *
 * @author ASUS
 */


import modele.Voyage;
import modele.VoyageAvion;
import modele.VoyageBus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class voyageDAO {

    // Transforme une ligne de la table en objet VoyageAvion ou VoyageBus
    private Voyage creerVoyage(ResultSet rs) throws SQLException {
        int id = rs.getInt("idVoyage");
        String dest = rs.getString("destination");
        java.util.Date dd = rs.getDate("dateDepart");
        java.util.Date dr = rs.getDate("dateRetour");
        double prix = rs.getDouble("prix");

        if ("Avion".equals(rs.getString("typeVoyage"))) {
            return new VoyageAvion(id, dest, dd, dr, prix, rs.getString("numeroVol"));
        }
        return new VoyageBus(id, dest, dd, dr, prix, rs.getInt("capaciteBus"));
    }

    // Remplit les paramètres 1 à 7 (communs à l'ajout et à la modification)
    private void remplir(PreparedStatement ps, Voyage v) throws SQLException {
        ps.setString(1, v.getDestination());
        ps.setDate(2, new java.sql.Date(v.getDateDep().getTime()));
        ps.setDate(3, new java.sql.Date(v.getDateRet().getTime()));
        ps.setDouble(4, v.getPrix());
        ps.setString(5, v.getType());
        if (v instanceof VoyageAvion) {
            ps.setString(6, ((VoyageAvion) v).getNumVol());
            ps.setNull(7, Types.INTEGER);
        } else {
            ps.setNull(6, Types.VARCHAR);
            ps.setInt(7, ((VoyageBus) v).getCapaciteBus());
        }
    }

    public void ajouter(Voyage v, String nomAg) throws SQLException {
        String sql = "INSERT INTO voyage (destination, dateDepart, dateRetour, prix, typeVoyage, numeroVol, capaciteBus, nomAg) "
                   + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection cn = connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, v);
            ps.setString(8, nomAg);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setId(keys.getInt(1));
            }
        }
    }

    public void modifier(Voyage v) throws SQLException {
        String sql = "UPDATE voyage SET destination=?, dateDepart=?, dateRetour=?, prix=?, "
                   + "typeVoyage=?, numeroVol=?, capaciteBus=? WHERE idVoyage=?";
        try (Connection cn = connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, v);
            ps.setInt(8, v.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idVoyage) throws SQLException {
        try (Connection cn = connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM voyage WHERE idVoyage=?")) {
            ps.setInt(1, idVoyage);
            ps.executeUpdate();
        }
    }

    public Voyage rechercherParId(int idVoyage) throws SQLException {
        try (Connection cn = connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM voyage WHERE idVoyage=?")) {
            ps.setInt(1, idVoyage);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return creerVoyage(rs);
            }
        }
        return null;
    }

    public List<Voyage> listerTous(String nomAg) throws SQLException {
        return lister("SELECT * FROM voyage WHERE nomAg=? ORDER BY idVoyage", nomAg);
    }

    public List<Voyage> filtrerParDestination(String nomAg, String destination) throws SQLException {
        return lister("SELECT * FROM voyage WHERE nomAg=? AND destination LIKE ? ORDER BY idVoyage",
                      nomAg, "%" + destination + "%");
    }

    public List<Voyage> filtrerParType(String nomAg, String type) throws SQLException {
        return lister("SELECT * FROM voyage WHERE nomAg=? AND typeVoyage=? ORDER BY idVoyage",
                      nomAg, type);
    }

    private List<Voyage> lister(String sql, String... params) throws SQLException {
        List<Voyage> liste = new ArrayList<>();
        try (Connection cn = connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(creerVoyage(rs));
            }
        }
        return liste;
    }
}
