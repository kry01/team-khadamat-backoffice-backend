package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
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
}
