package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(
        name = "pret_referentiel",
        schema = "dbo",
        indexes = {
                @Index(name = "idx_pret_ref_list", columnList = "liste_code"),
                @Index(name = "idx_pret_ref_parent", columnList = "liste_code, parent_code")
        }
)
public class PretReferentiel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "liste_code", length = 60, nullable = false)
    private String listCode;

    @Column(name = "parent_code", length = 80)
    private String parentCode;

    @Column(name = "code", length = 80, nullable = false)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 220, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 220)
    private String labelAr;

    @Column(name = "ordre_affichage", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "actif", columnDefinition = "BIT DEFAULT 1")
    private Boolean active = true;

    public boolean isActive() {
        return !Boolean.FALSE.equals(active);
    }
}
