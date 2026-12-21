package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Barème des primes bimestrielles par (Échelle × Échelon).
 * Utilisé pour le calcul dynamique de la Quotité Cessible (QC) de la prime.
 */
@Entity
@Data
@Table(
        name = "pret_bareme_prime",
        schema = "dbo",
        uniqueConstraints = @UniqueConstraint(name = "uk_pret_bareme_prime_echelle_echelon", columnNames = {"echelle", "echelon"})
)
public class PretBaremePrime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "echelle", length = 10, nullable = false)
    private String echelle;

    @Column(name = "echelon", length = 10, nullable = false)
    private String echelon;

    @Column(name = "montant_prime", precision = 18, scale = 2, nullable = false)
    private BigDecimal montantPrime = BigDecimal.ZERO;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime updatedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
