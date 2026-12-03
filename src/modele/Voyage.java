/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modele;

import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class Voyage {
    private int idVoyage;
    private String destination;
    private Date dateDepart;
    private Date dateRetour;
    private double prix;

    public Voyage() {}

    public Voyage(int idVoyage, String destination, Date dateDepart, Date dateRetour, double prix) {
        this.idVoyage = idVoyage;
        this.destination = destination;
        this.dateDepart = dateDepart;
        this.dateRetour = dateRetour;
        this.prix = prix;
    }

    public int getId() { return idVoyage; }
    public void setId(int id) { this.idVoyage = id; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public Date getDateDep() { return dateDepart; }
    public void setDateDep(Date d) { this.dateDepart = d; }
    public Date getDateRet() { return dateRetour; }
    public void setDateRet(Date d) { this.dateRetour = d; }
    public double getPrix() { return prix; }
    public void setPrix(double p) { this.prix = p; }

    public abstract String getType();

    public String Afficher() {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        return getType() + " #" + idVoyage + " -> " + destination
             + " (" + f.format(dateDepart) + " au " + f.format(dateRetour) + ") " + prix + " DA";
    }

   
}
