package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_document_version", schema = "dbo")
public class PretDocumentVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_document_id", nullable = false)
    private Long requestDocumentId;

    @Column(name = "fichier_id", nullable = false)
    private Long fileId;

    @Column(name = "numero_version", nullable = false)
    private Integer versionNumber;

    @Column(name = "statut", length = 30, nullable = false)
    private String status = "DEPOSE";

    @Nationalized
    @Column(name = "commentaire", length = 500)
    private String comment;

    @Column(name = "utilisateur_id", nullable = false)
    private Long uploadedBy;

    @Column(name = "date_upload", nullable = false)
    private LocalDateTime uploadedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
