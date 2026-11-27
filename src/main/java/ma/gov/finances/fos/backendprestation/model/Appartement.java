package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Appartement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private CentreEstivage centreEstivage;
    private String numeroAppartement;
    private String code;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;
    private boolean disponible;
    private double prixHauteSaison;
    private double prix2;
    private int nbPlaces;

}
