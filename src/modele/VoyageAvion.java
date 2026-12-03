/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modele;

import java.util.Date;

/**
 *
 * @author ASUS
 */
public class VoyageAvion extends Voyage{
   private String numVol;

    public VoyageAvion() {}

    public VoyageAvion(int id, String destination, Date dDep, Date dRet, double prix, String numVol) {
        super(id, destination, dDep, dRet, prix);
        this.numVol = numVol;
    }

    public String getNumVol() { return numVol; }
    public void setNumVol(String v) { this.numVol = v; }

    @Override
    public String getType() { return "Avion"; }

    @Override
    public String Afficher() { return super.Afficher() + " | Vol num: " + numVol; }
}

