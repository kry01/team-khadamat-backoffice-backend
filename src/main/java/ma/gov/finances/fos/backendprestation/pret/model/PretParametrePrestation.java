package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_parametre_prestation", schema = "dbo")
public class PretParametrePrestation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_param_version"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPrestationVersion version;

    @Column(name = "code", length = 60, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 200, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 200)
    private String labelAr;

    @Column(name = "categorie_param", length = 20, nullable = false)
    private String category = "INFO";

    @Column(name = "type_valeur", length = 20, nullable = false)
    private String valueType = "TEXT";

    @Nationalized
    @Column(name = "valeur_defaut", length = 500)
    private String defaultValue;

    @Nationalized
    @Column(name = "unite", length = 50)
    private String unit;

    @Nationalized
    @Column(name = "options_json", columnDefinition = "NVARCHAR(MAX)")
    private String optionsJson;

    @Column(name = "obligatoire", nullable = false)
    private boolean required;

    @Nationalized
    @Column(name = "aide", length = 500)
    private String helpText;

    @Nationalized
    @Column(name = "aide_ar", length = 500)
    private String helpTextAr;

    @Column(name = "etape_code", length = 60)
    private String stepCode;

    @Column(name = "visible_front", nullable = false)
    private boolean visibleFront = true;

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "actif", nullable = false)
    private boolean active = true;
}
