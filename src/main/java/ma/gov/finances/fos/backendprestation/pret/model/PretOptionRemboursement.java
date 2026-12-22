package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Data
@Table(name = "pret_option_remboursement", schema = "dbo")
public class PretOptionRemboursement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_option_remb_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "type_beneficiaire", length = 20, nullable = false)
    private String beneficiaryType;

    @Column(name = "mode", length = 30, nullable = false)
    private String mode;

    @Column(name = "nb_echeances_min", nullable = false)
    private Integer minInstalments;

    @Column(name = "nb_echeances_max", nullable = false)
    private Integer maxInstalments;

    @Column(name = "frequence", length = 20, nullable = false)
    private String frequency;

    @Column(name = "echelle_min")
    private Integer minGrade;

    @Column(name = "echelle_max")
    private Integer maxGrade;

    @Column(name = "montant_plafond", precision = 18, scale = 2)
    private BigDecimal amountCap;

    /** Lien optionnel vers une formule/plage spécifique (pret_plage_montant.id). Null = applicable à toutes les formules. */
    @Column(name = "plage_montant_id")
    private Long rangeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plage_montant_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_option_remb_plage"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPlageMontant range;
}
