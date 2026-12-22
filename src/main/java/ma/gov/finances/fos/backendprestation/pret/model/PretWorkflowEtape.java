package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_workflow_etape", schema = "dbo")
public class PretWorkflowEtape {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_workflow_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 200, nullable = false)
    private String backofficeLabel;

    @Nationalized
    @Column(name = "libelle_front", length = 200, nullable = false)
    private String frontofficeLabel;

    @Nationalized
    @Column(name = "libelle_front_ar", length = 200)
    private String frontofficeLabelAr;

    @Nationalized
    @Column(name = "description_front", length = 500)
    private String frontDescription;

    @Nationalized
    @Column(name = "description_front_ar", length = 500)
    private String frontDescriptionAr;

    @Column(name = "ordre", nullable = false)
    private Integer stepOrder = 1;

    @Column(name = "role_responsable", length = 50, nullable = false)
    private String responsibleRole;

    @Column(name = "action_attendue_adherent", length = 40, nullable = false)
    private String expectedMemberAction = "NONE";

    @Column(name = "delai")
    private Integer slaDays;

    @Column(name = "condition_application", length = 40, nullable = false)
    private String condition = "ALL";

    @Nationalized
    @Column(name = "transitions_json", columnDefinition = "NVARCHAR(MAX)")
    private String transitionsJson;

    @Column(name = "couleur_statut", length = 20, nullable = false)
    private String badgeKind = "neutral";

    @Column(name = "est_initial", nullable = false)
    private boolean initialState;

    @Column(name = "est_final", nullable = false)
    private boolean finalState;
}
