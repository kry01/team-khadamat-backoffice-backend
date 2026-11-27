package ma.gov.finances.fos.backendprestation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Beneficiaire d'un ordre de virement, au format attendu par OVGenerator. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaireSubventionPcDTO {

    private String ppr;
    private String nomComplet;
    private String rib;
    private double montant;
    private String cin;
    private String matricule;
}