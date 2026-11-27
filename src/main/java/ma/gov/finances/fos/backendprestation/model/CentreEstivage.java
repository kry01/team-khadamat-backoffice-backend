package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class CentreEstivage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;            // ex: CEN-AGD-01
    private String nom;             // Centre Estivage Agadir
    private String ville;           // Agadir
    private String region;          // Souss-Massa
    private boolean disponible;
    private String typeLogement;    // fondation / location
    private Integer capaciteMax;    // Nombre de personnes
    private Integer nombreAppartements;
    private Integer appartementsDisponibles;
    private int actif;
    private int retraite;
    private boolean serviceNettoyage;
    private double montantNettoyage;
    private String description;
}
