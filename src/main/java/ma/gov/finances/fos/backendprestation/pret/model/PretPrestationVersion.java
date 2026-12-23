package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_prestation_version", schema = "dbo")
public class PretPrestationVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version_lock", nullable = false)
    private Long versionLock;

    @Column(name = "prestation_id", nullable = false)
    private Long prestationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prestation_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_version_prestation"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestation prestation;

    @Column(name = "version", length = 40, nullable = false)
    private String versionNumber;

    @Nationalized
    @Column(name = "titre_campagne", length = 200, nullable = false)
    private String campaignTitle;

    @Nationalized
    @Column(name = "titre_campagne_ar", length = 200)
    private String campaignTitleAr;

    @Column(name = "date_debut")
    private LocalDate startDate;

    @Column(name = "heure_debut", length = 5)
    private String startTime;

    @Column(name = "date_fin")
    private LocalDate endDate;

    @Column(name = "heure_fin", length = 5)
    private String endTime;

    @Column(name = "statut", length = 20, nullable = false)
    private String status = "BROUILLON";

    @Nationalized
    @Column(name = "description", length = 2000)
    private String description;

    @Nationalized
    @Column(name = "description_ar", length = 2000)
    private String descriptionAr;

    @Column(name = "taux_annuel", precision = 8, scale = 4, nullable = false)
    private BigDecimal annualRate = BigDecimal.ZERO;

    @Column(name = "budget", precision = 18, scale = 2)
    private BigDecimal budget;

    @Column(name = "nature_prestation", length = 20)
    private String nature = "PRET";

    @Column(name = "nombre_places")
    private Integer maxPlaces;

    @Column(name = "budget_pret", precision = 18, scale = 2)
    private BigDecimal budgetPret;

    @Column(name = "budget_don", precision = 18, scale = 2)
    private BigDecimal budgetDon;

    @Column(name = "places_pret")
    private Integer placesPret;

    @Column(name = "places_don")
    private Integer placesDon;

    @Column(name = "mode_traitement", length = 30)
    private String processingMode = "MANUAL";

    /** RG_BiMen_03 : nombre d'échéances bimestrielles de décalage (n) pour les prêts en traitement manuel. */
    @Column(name = "decalage_echeances_prime")
    private Integer primeFirstDueShift = 0;

    /** Phase de saisie du RIB du notaire par le gestionnaire métier : NONE | CREATION | COMPLEMENT. */
    @Column(name = "phase_saisie_rib_notaire", length = 30)
    private String notaryRibPhase = "NONE";

    @Column(name = "plafond_commun")
    private Boolean sharedQuota = true;

    @Column(name = "mode_plafond", length = 20)
    private String quotaMode = "BUDGET";

    @Column(name = "ancien_budget", precision = 18, scale = 2)
    private BigDecimal previousBudget;

    @Column(name = "augmentation_budget", precision = 18, scale = 2)
    private BigDecimal budgetAugmentation;

    @Nationalized
    @Column(name = "historique_augmentations_budget_json", columnDefinition = "NVARCHAR(MAX)")
    private String budgetAugmentationsJson;

    @Nationalized
    @Column(name = "historique_augmentations_places_json", columnDefinition = "NVARCHAR(MAX)")
    private String placesAugmentationsJson;

    @Column(name = "autoriser_desistement", nullable = false)
    private boolean allowWithdrawal = true;

    @Column(name = "statuts_desistement", length = 200, nullable = false)
    private String withdrawalStatuses = "ENVOYE";

    @Nationalized
    @Column(name = "avantages_json", columnDefinition = "NVARCHAR(MAX)")
    private String advantagesJson;

    @Column(name = "date_publication")
    private LocalDateTime publishedAtUtc;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime updatedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
