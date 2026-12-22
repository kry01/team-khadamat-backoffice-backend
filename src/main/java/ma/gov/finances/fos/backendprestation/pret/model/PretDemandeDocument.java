package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Data
@Table(name = "pret_demande_document", schema = "dbo")
public class PretDemandeDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_doc_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "piece_id")
    private Long requiredDocumentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piece_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_doc_piece"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretPieceJustificative requiredDocument;

    @Nationalized
    @Column(name = "nature", length = 200, nullable = false)
    private String nature;

    @Column(name = "obligatoire", nullable = false)
    private boolean mandatory = true;
}
