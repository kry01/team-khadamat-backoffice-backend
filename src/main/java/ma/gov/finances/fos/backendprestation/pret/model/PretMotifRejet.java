package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_motif_rejet", schema = "dbo")
public class PretMotifRejet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 250, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 250)
    private String labelAr;

    @Column(name = "categorie", length = 30, nullable = false)
    private String category = "METIER";

    @Column(name = "actif", nullable = false)
    private boolean active = true;
}
