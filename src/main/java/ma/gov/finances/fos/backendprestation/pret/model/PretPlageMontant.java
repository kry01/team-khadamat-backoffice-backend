package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

@Entity
@Data
@Table(name = "pret_plage_montant", schema = "dbo")
public class PretPlageMontant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @Nationalized
    @Column(name = "libelle", length = 200)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 200)
    private String labelAr;

    @Column(name = "echelle_min")
    private Integer minGrade;

    @Column(name = "echelle_max")
    private Integer maxGrade;

    @Column(name = "montant_min", precision = 18, scale = 2, nullable = false)
    private BigDecimal minAmount;

    @Column(name = "montant_max", precision = 18, scale = 2, nullable = false)
    private BigDecimal maxAmount;

    @Column(name = "palier", precision = 18, scale = 2, nullable = false)
    private BigDecimal stepAmount;

    @Column(name = "duree_max_ans")
    private Integer maxYears;

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;
}
