package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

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

    @Column(name = "etape_id")
    private Long workflowStepId;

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
