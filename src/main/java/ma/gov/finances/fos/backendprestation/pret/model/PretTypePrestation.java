package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_type_prestation", schema = "dbo")
public class PretTypePrestation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 40, nullable = false, unique = true)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 160, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 160)
    private String labelAr;

    @Nationalized
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "icone", length = 40, nullable = false)
    private String icon = "wallet";

    @Nationalized
    @Column(name = "template_config_json", columnDefinition = "NVARCHAR(MAX)")
    private String templateConfigJson;
}
