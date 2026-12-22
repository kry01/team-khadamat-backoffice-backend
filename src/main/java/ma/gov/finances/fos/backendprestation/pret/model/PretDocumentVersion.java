package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_document_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_doc_ver_demande_doc"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemandeDocument requestDocument;

    @Column(name = "fichier_id", nullable = false)
    private Long fileId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fichier_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_doc_ver_fichier"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretFichierStocke file;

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
