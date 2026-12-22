package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_role_perm_role"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretRole role;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_role_perm_perm"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPermission permission;
}
