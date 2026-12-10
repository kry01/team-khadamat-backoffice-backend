package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(
        name = "pret_user_role",
        schema = "dbo",
        uniqueConstraints = @UniqueConstraint(name = "uq_pret_user_role", columnNames = {"gestionnaire_id", "role_id"})
)
public class PretUserRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gestionnaire_id", nullable = false)
    private Long gestionnaireId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;
}
