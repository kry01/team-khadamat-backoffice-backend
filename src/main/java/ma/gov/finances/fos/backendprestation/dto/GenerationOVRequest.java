package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

import java.util.List;

@Data
public class GenerationOVRequest {
    private String prestation;
    private String annee;
    private List<Long> idsDossiers;
    private String typeOV;
    private String dateUNL;
    private String typeRemboursement;
    private boolean estExtourne;
}

