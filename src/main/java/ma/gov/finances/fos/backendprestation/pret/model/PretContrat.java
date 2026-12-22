package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "pret_contrat", schema = "dbo")
public class PretContrat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_contrat", length = 60, nullable = false, unique = true)
    private String contractNumber;

    @Column(name = "demande_id", nullable = false, unique = true)
    private Long requestId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_contrat_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "montant_accorde", precision = 18, scale = 2, nullable = false)
    private BigDecimal grantedAmount;

    @Column(name = "duree", nullable = false)
    private Integer instalments;

    @Column(name = "taux", precision = 8, scale = 4, nullable = false)
    private BigDecimal rate = BigDecimal.ZERO;

    @Column(name = "frais", precision = 18, scale = 2, nullable = false)
    private BigDecimal fees = BigDecimal.ZERO;

    @Column(name = "assurance", precision = 18, scale = 2, nullable = false)
    private BigDecimal insurance = BigDecimal.ZERO;

    @Column(name = "contribution", precision = 18, scale = 2, nullable = false)
    private BigDecimal contribution = BigDecimal.ZERO;

    @Column(name = "date_effet", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "statut", length = 30, nullable = false)
    private String status = "ACTIF";
}
