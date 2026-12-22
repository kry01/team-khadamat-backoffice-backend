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
@Table(name = "pret_charge_prestation", schema = "dbo")
public class PretChargePrestation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_charge_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Column(name = "type_charge", length = 40, nullable = false)
    private String chargeType;

    @Column(name = "taux_pourcent", precision = 8, scale = 4)
    private BigDecimal ratePercent;

    @Column(name = "montant_fixe", precision = 18, scale = 2)
    private BigDecimal fixedAmount;

    @Column(name = "capital_min", precision = 18, scale = 2)
    private BigDecimal minCapital;

    @Column(name = "capital_max", precision = 18, scale = 2)
    private BigDecimal maxCapital;

    @Column(name = "type_beneficiaire", length = 20, nullable = false)
    private String beneficiaryType = "ALL";

    @Nationalized
    @Column(name = "description", length = 400)
    private String description;

    @Nationalized
    @Column(name = "description_ar", length = 400)
    private String descriptionAr;

    @Column(name = "a_confirmer", nullable = false)
    private boolean toConfirm;

    /** Variable du dossier conditionnant l'application de la charge : NONE | DURATION_YEARS | DURATION_MONTHS | INSTALMENTS | AMOUNT | GRADE | REPAYMENT_MODE. */
    @Column(name = "condition_champ", length = 60)
    private String conditionField;

    /** Opérateur de condition : BETWEEN | GT | GTE | LT | LTE | EQ | NEQ. */
    @Column(name = "condition_operateur", length = 20)
    private String conditionOperator;

    /** Valeur de référence (ou borne min si BETWEEN). */
    @Column(name = "condition_val_min", length = 100)
    private String conditionValue;

    /** Borne max (utilisée si condition_operateur = BETWEEN). */
    @Column(name = "condition_val_max", length = 100)
    private String conditionValueMax;
}
