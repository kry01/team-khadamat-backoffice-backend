package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "lieu_travail_region")
@Data
public class LieuTravailRegion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codeLt;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String lieuTravail;
    private String codeRegion;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String region;
}
