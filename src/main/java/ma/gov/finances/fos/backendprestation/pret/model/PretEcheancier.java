package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.ZoneId;

@Entity
@Data
@Table(name = "pret_echeancier", schema = "dbo")
public class PretEcheancier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contrat_id", nullable = false)
    private Long contractId;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "date_generation", nullable = false)
    private LocalDate generatedDate = LocalDate.now(ZoneId.of("Africa/Casablanca"));
}
