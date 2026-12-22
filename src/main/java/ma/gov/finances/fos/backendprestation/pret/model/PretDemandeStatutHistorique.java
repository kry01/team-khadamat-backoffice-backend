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
@Table(name = "pret_demande_statut_historique", schema = "dbo")
public class PretDemandeStatutHistorique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_hist_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "etape_id")
    private Long workflowStepId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_hist_etape"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretWorkflowEtape workflowStep;

    @Column(name = "ancien_statut", length = 40)
    private String previousStatus;

    @Column(name = "nouveau_statut", length = 40, nullable = false)
    private String newStatus;

    @Column(name = "acteur_id", nullable = false)
    private Long actorId;

    @Nationalized
    @Column(name = "acteur_nom", length = 200)
    private String actorName;

    @Column(name = "role_acteur", length = 60)
    private String actorRole;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime actionAtUtc = LocalDateTime.now(ZoneOffset.UTC);

    @Nationalized
    @Column(name = "commentaire", length = 1000)
    private String comment;
}
