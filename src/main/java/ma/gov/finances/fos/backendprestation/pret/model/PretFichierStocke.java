package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_fichier_stocke", schema = "dbo")
public class PretFichierStocke {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cle_stockage", length = 120, nullable = false, unique = true)
    private String storageKey;

    @Nationalized
    @Column(name = "nom_original", length = 255, nullable = false)
    private String originalName;

    @Column(name = "content_type", length = 120, nullable = false)
    private String contentType;

    @Column(name = "taille_octets", nullable = false)
    private Long sizeBytes;

    @Column(name = "sha256", length = 64, nullable = false)
    private String sha256;

    @Column(name = "utilisateur_id", nullable = false)
    private Long uploadedBy;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime createdAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
