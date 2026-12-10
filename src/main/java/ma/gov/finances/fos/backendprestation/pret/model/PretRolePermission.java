package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(
        name = "pret_role_permission",
        schema = "dbo",
        uniqueConstraints = @UniqueConstraint(name = "uq_pret_role_perm", columnNames = {"role_id", "permission_id"})
)
public class PretRolePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;
}
