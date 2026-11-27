package ma.gov.finances.fos.backendprestation.dto;

import ma.gov.finances.fos.backendprestation.model.Devise;

public class DeviseDTO {

    private String code;
    private String libelle;
    private double tauxChange;
    private boolean parDefaut;

    public DeviseDTO(Devise devise) {
        this.code = devise.getCode();
        this.libelle = devise.getLibelle();
        this.tauxChange = devise.getTauxChange();
        this.parDefaut = devise.isParDefaut();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getTauxChange() {
        return tauxChange;
    }

    public void setTauxChange(double tauxChange) {
        this.tauxChange = tauxChange;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    public void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }
}
