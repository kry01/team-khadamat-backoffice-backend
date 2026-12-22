package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import ma.gov.finances.fos.backendprestation.model.Gestionnaire;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestionnaire_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_user_role_gestionnaire"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Gestionnaire gestionnaire;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_user_role_role"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretRole role;
}
