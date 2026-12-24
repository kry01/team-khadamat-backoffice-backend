package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

@Entity
@Data
@Table(
        name = "pret_demande",
        schema = "dbo",
        indexes = {
                @Index(name = "idx_pret_demande_matricule", columnList = "matricule"),
                @Index(name = "idx_pret_demande_numero_dossier", columnList = "numero_dossier")
        }
)
public class PretDemande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version_lock", nullable = false)
    private Long versionLock;

    @Column(name = "numero_dossier", length = 60)
    private String dossierNumber;

    @Column(name = "adherent_id", nullable = false)
    private Long memberId;

    @Column(name = "matricule")
    private Integer matricule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adherent_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_adherent"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Adherent adherent;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @Column(name = "plage_id")
    private Long rangeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "rib_id")
    private Long ribId;

    @Column(name = "rib_snapshot", length = 24)
    private String ribSnapshot;

    @Column(name = "echelle_snapshot")
    private Integer gradeSnapshot;

    @Nationalized
    @Column(name = "adherent_snapshot_json", columnDefinition = "NVARCHAR(MAX)")
    private String memberSnapshotJson;

    @Column(name = "montant_demande", precision = 18, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "duree")
    private Integer instalments;

    @Column(name = "duree_ans")
    private Integer durationYears;

    @Column(name = "mode_remboursement", length = 30)
    private String repaymentMode;

    @Column(name = "statut", length = 40, nullable = false)
    private String status = "BROUILLON";

    @Column(name = "etape_courante_front", nullable = false)
    private Integer currentFrontStep = 0;

    @Nationalized
    @Column(name = "motif_demande", length = 1000)
    private String purpose;

    @Nationalized
    @Column(name = "notaire_nom", length = 160)
    private String notarySurname;

    @Nationalized
    @Column(name = "notaire_prenom", length = 160)
    private String notaryGivenName;

    @Nationalized
    @Column(name = "notaire_email", length = 254)
    private String notaryEmail;

    @Nationalized
    @Column(name = "notaire_telephone", length = 40)
    private String notaryPhone;

    @Nationalized
    @Column(name = "notaire_adresse", length = 500)
    private String notaryAddress;

    @Column(name = "notaire_rib", length = 24)
    private String notaryRib;

    @Nationalized
    @Column(name = "parametres_saisis_json", columnDefinition = "NVARCHAR(MAX)")
    private String customParametersJson;

    @Column(name = "montant_echeance", precision = 18, scale = 2)
    private BigDecimal instalmentAmount;

    @Column(name = "frais_dossier", precision = 18, scale = 2)
    private BigDecimal processingFee;

    @Column(name = "montant_assurance", precision = 18, scale = 2)
    private BigDecimal insuranceAmount;

    @Column(name = "net_a_verser", precision = 18, scale = 2)
    private BigDecimal netDisbursed;

    @Column(name = "date_debut")
    private LocalDate startDate;

    @Column(name = "date_fin")
    private LocalDate endDate;

    @Nationalized
    @Column(name = "dernier_message", length = 1000)
    private String lastMessage;

    @Column(name = "gestionnaire_id")
    private Long assignedManagerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestionnaire_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_gestionnaire"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Gestionnaire assignedManager;

    @Column(name = "date_creation", nullable = false)
    private LocalDate createdDate = LocalDate.now(ZoneId.of("Africa/Casablanca"));

    @Column(name = "date_soumission")
    private LocalDate submittedDate;

    @Column(name = "date_desistement")
    private LocalDate withdrawnDate;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime updatedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
