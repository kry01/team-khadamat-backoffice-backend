package ma.gov.finances.fos.backendprestation.service;

import lombok.Data;

@Data
public class CentreDisponibilite {
    private Long centreId;
    private String nom;
    private int placesTotales;
    private int placesDisponibles;
    private int placesOccupees;
    private int appartementsDisponibles;

    // Quotas
    private int quotaRetraites;
    private int quotaActifs;
    private int retraitesAttribues;
    private int actifsAttribues;

    public int getRetraitesRestants() {
        return quotaRetraites - retraitesAttribues;
    }

    public int getActifsRestants() {
        return quotaActifs - actifsAttribues;
    }
}

@Data
class FactureDisponibilite {
    private Long factureId;
    private String type;
    private double montant;
    private int quotaRetraites;
    private int quotaActifs;
    private int retraitesAttribues;
    private int actifsAttribues;

    public int getRetraitesRestants() {
        return quotaRetraites - retraitesAttribues;
    }
    public int getActifsRestants() {
        return quotaActifs - actifsAttribues;
    }


}