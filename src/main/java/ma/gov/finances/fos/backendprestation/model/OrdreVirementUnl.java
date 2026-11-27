package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Data
public class OrdreVirementUnl {
    @Id
    private UUID _id;

    private String ref;

    private String prestation;

    private String fichierOV;

    private  String fichierUNL;

    private LocalDate dateGenerationOv;

    private LocalDate dateVirementOv;

    private Integer nombreDossiers;

    private double montantTotal;

    private String typeOV;

    private String pathFichierOV;

    private String pathFichierUNL;

    private String typeRemboursement;

    private Integer numeroUNL;
    private Boolean estExtourne = false;
}
