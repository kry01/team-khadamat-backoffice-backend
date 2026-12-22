package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_eval_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "regle_id")
    private Long ruleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regle_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_eval_regle"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretRegleEligibilite rule;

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
