package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class SituationAdherent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer matricule;
    private Integer nbrEnfants;
    private double impayesCotisation;
    private double impayesPretsSurPrime;
    private double impayesPretSurSalaire;
    private double releve;
    private double resteKaria;
    private Boolean beneficiairePrestationLogement;
    private Boolean beneficiairePretLogement;
    private Boolean beneficiaireProjetLogement;
    private Boolean beneficiaireRistourne;
    private Double quotiteCessible;
}
