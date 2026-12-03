/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modele;

/**
 *
 * @author ASUS
 */
import java.util.Date;

public class VoyageBus extends Voyage {
    private int capaciteBus;

    public VoyageBus() {}

    public VoyageBus(int id, String destination, Date dDep, Date dRet, double prix, int capaciteBus) {
        super(id, destination, dDep, dRet, prix);
        this.capaciteBus = capaciteBus;
    }

    public int getCapaciteBus() { return capaciteBus; }
    public void setCapaciteBus(int cpt) { this.capaciteBus = cpt; }

    @Override
    public String getType() { return "Bus"; }

    @Override
    public String Afficher() { return super.Afficher() + " | Capacité: " + capaciteBus; }
}
