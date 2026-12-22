package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_etape_parcours_front", schema = "dbo")
public class PretEtapeParcoursFront {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_etape_front_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 60, nullable = false)
    private String code;

    @Column(name = "type_etape", length = 40, nullable = false)
    private String stepType;

    @Nationalized
    @Column(name = "libelle", length = 200, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 200)
    private String labelAr;

    @Nationalized
    @Column(name = "description", length = 600)
    private String description;

    @Nationalized
    @Column(name = "description_ar", length = 600)
    private String descriptionAr;

    @Nationalized
    @Column(name = "texte_consentement", length = 2000)
    private String consentText;

    @Nationalized
    @Column(name = "texte_consentement_ar", length = 2000)
    private String consentTextAr;

    @Column(name = "obligatoire", nullable = false)
    private boolean mandatory = true;

    @Column(name = "ordre", nullable = false)
    private Integer stepOrder = 1;

    @Column(name = "condition_application", length = 40, nullable = false)
    private String condition = "ALL";

    @Column(name = "actif", nullable = false)
    private boolean active = true;
}
