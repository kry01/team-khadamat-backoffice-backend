package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

@Data
public class BeneficiaireVirementDTO {
    private String ppr;
    private String nomComplet;
    private String rib;
    private Double montant;
    private String cin;
    private String matricule;
}
