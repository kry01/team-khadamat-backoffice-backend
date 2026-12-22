package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_regle_eligibilite", schema = "dbo")
public class PretRegleEligibilite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_regle_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 60, nullable = false)
    private String code;

    @Column(name = "type_regle", length = 50, nullable = false)
    private String ruleType;

    /** Champ Adhérent / SituationAdherent ciblé pour les conditions personnalisées (ex: ADHERENT.DIRECTION, SITUATION.NBR_ENFANTS). */
    @Column(name = "champ_adherent", length = 80)
    private String adherentField;

    @Nationalized
    @Column(name = "libelle", length = 300, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 300)
    private String labelAr;

    @Column(name = "population_cible", length = 20, nullable = false)
    private String targetPopulation = "ALL";

    @Column(name = "operateur", length = 20, nullable = false)
    private String operator = "GTE";

    @Nationalized
    @Column(name = "valeur_reference", length = 300)
    private String referenceValue;

    @Nationalized
    @Column(name = "parametres", columnDefinition = "NVARCHAR(MAX)")
    private String parametersJson;

    @Column(name = "effet", length = 20, nullable = false)
    private String effect = "BLOQUANT";

    @Nationalized
    @Column(name = "message_refus", length = 500)
    private String failureMessage;

    @Nationalized
    @Column(name = "message_refus_ar", length = 500)
    private String failureMessageAr;

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "actif", nullable = false)
    private boolean active = true;
}
