package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_evaluation_regle", schema = "dbo")
public class PretEvaluationRegle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @Column(name = "regle_id", nullable = false)
    private Long ruleId;

    @Column(name = "resultat", length = 20, nullable = false)
    private String result;

    @Nationalized
    @Column(name = "valeur", length = 300)
    private String examinedValue;

    @Nationalized
    @Column(name = "commentaire", length = 500)
    private String comment;

    @Column(name = "date_evaluation", nullable = false)
    private LocalDateTime evaluatedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
