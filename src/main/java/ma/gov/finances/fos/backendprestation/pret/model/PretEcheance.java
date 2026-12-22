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
@Table(name = "pret_echeance", schema = "dbo")
public class PretEcheance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "echeancier_id", nullable = false)
    private Long scheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echeancier_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_echeance_echeancier"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretEcheancier schedule;

    @Column(name = "numero", nullable = false)
    private Integer number;

    @Column(name = "date_echeance", nullable = false)
    private LocalDate dueDate;

    @Column(name = "montant", precision = 18, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "capital", precision = 18, scale = 2, nullable = false)
    private BigDecimal principal;

    @Column(name = "charges", precision = 18, scale = 2, nullable = false)
    private BigDecimal charges = BigDecimal.ZERO;

    @Column(name = "statut", length = 30, nullable = false)
    private String status = "ATTENDUE";
}
