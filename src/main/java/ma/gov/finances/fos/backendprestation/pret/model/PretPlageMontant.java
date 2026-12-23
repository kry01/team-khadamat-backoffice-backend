package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_plage_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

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

    @Column(name = "duree_max_mois")
    private Integer maxMonths;

    @Column(name = "nature_formule", length = 20)
    private String benefitKind = "PRET";

    @Column(name = "population", length = 20)
    private String beneficiaryType = "ALL";

    @Column(name = "mode_calcul", length = 20)
    private String calculationMode = "RANGE";

    @Column(name = "pourcentage_montant", precision = 8, scale = 4)
    private BigDecimal percentageRate;

    @Column(name = "places_allouees")
    private Integer allocatedPlaces;

    @Column(name = "budget_alloue", precision = 18, scale = 2)
    private BigDecimal allocatedBudget;

    @Column(name = "ancien_budget_alloue", precision = 18, scale = 2)
    private BigDecimal previousAllocatedBudget;

    @Column(name = "augmentation_budget_alloue", precision = 18, scale = 2)
    private BigDecimal allocatedBudgetAugmentation;

    @Nationalized
    @Column(name = "historique_augmentations_budget_json", columnDefinition = "NVARCHAR(MAX)")
    private String allocatedBudgetAugmentationsJson;

    @Nationalized
    @Column(name = "historique_augmentations_places_json", columnDefinition = "NVARCHAR(MAX)")
    private String allocatedPlacesAugmentationsJson;

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;
}
