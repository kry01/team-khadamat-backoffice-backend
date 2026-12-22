package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_echeancier_contrat"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretContrat contrat;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "date_generation", nullable = false)
    private LocalDate generatedDate = LocalDate.now(ZoneId.of("Africa/Casablanca"));
}
