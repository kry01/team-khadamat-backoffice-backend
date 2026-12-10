package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_permission", schema = "dbo")
public class PretPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 80, nullable = false, unique = true)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 200, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "groupe", length = 80, nullable = false)
    private String groupName;

    @Column(name = "ordre", nullable = false)
    private Integer displayOrder = 1;
}
