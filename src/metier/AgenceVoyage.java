/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package metier;

import Dao.voyageDAO;
import modele.Voyage;
import modele.VoyageAvion;
import modele.VoyageBus;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AgenceVoyage {
    private String nom;
    private List<Voyage> voyages = new ArrayList<>();   // 1 agence gère 0..* voyages
    private voyageDAO dao = new voyageDAO();

    public AgenceVoyage() {}
    public AgenceVoyage(String nom) { this.nom = nom; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    // Contrôles de saisie : l'interface affiche le message de l'exception
    private void verifier(Voyage v) {
        if (v.getDestination() == null || v.getDestination().trim().isEmpty())
            throw new IllegalArgumentException("La destination est obligatoire.");
        if (v.getDateDep() == null || v.getDateRet() == null)
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        if (v.getDateRet().before(v.getDateDep()))
            throw new IllegalArgumentException("La date de retour doit être après la date de départ.");
        if (v.getPrix() <= 0)
            throw new IllegalArgumentException("Le prix doit être supérieur à 0.");
        if (v instanceof VoyageAvion) {
            String nv = ((VoyageAvion) v).getNumVol();
            if (nv == null || nv.trim().isEmpty())
                throw new IllegalArgumentException("Le numéro de vol est obligatoire.");
        } else if (v instanceof VoyageBus) {
            if (((VoyageBus) v).getCapaciteBus() <= 0)
                throw new IllegalArgumentException("La capacité du bus doit être supérieure à 0.");
        }
    }

    public boolean Ajouter(Voyage v) {
        verifier(v);
        try {
            dao.ajouter(v, nom);
            voyages.add(v);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean Modifier(Voyage v) {
        verifier(v);
        try {
            dao.modifier(v);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean Supprimer(int id) {
        try {
            dao.supprimer(id);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Voyage rechercher(int id) {
        try {
            return dao.rechercherParId(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Voyage> consulter() {
        try {
            voyages = dao.listerTous(nom);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return voyages;
    }

    public List<Voyage> FiltrerparDestination(String d) {
        try {
            return dao.filtrerParDestination(nom, d);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Voyage> FiltrerparType(String t) {
        try {
            return dao.filtrerParType(nom, t);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
