package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_role", schema = "dbo")
public class PretRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @Nationalized
    @Column(name = "nom", length = 120, nullable = false)
    private String name;

    @Nationalized
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "systeme", nullable = false)
    private boolean systemRole = false;

    @Column(name = "permissions_verrouillees", nullable = false)
    private boolean permissionsLocked = false;

    @Column(name = "actif", nullable = false)
    private boolean active = true;

    @Column(name = "parent_role_id")
    private Long parentRoleId;

    @Column(name = "structure_code", length = 60)
    private String structureCode;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime createdAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
