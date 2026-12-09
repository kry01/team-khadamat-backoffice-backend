package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;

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
