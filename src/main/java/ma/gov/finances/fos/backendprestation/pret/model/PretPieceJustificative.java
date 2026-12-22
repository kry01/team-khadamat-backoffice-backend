package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_piece_justificative", schema = "dbo")
public class PretPieceJustificative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_piece_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 60, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 250, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 250)
    private String labelAr;

    @Nationalized
    @Column(name = "description", length = 500)
    private String description;

    @Nationalized
    @Column(name = "description_ar", length = 500)
    private String descriptionAr;

    @Column(name = "obligatoire", nullable = false)
    private boolean mandatory = true;

    @Column(name = "type_document", length = 30, nullable = false)
    private String documentPhase = "PHASE_1";

    @Column(name = "extensions", length = 100, nullable = false)
    private String extensions = "pdf";

    @Column(name = "taille_max", nullable = false)
    private Long maxSizeBytes = 10485760L;

    @Column(name = "condition_application", length = 40, nullable = false)
    private String condition = "ALL";

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;
}
