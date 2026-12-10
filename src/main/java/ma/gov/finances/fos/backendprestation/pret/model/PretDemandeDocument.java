package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

@Entity
@Data
@Table(name = "pret_demande_document", schema = "dbo")
public class PretDemandeDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @Column(name = "piece_id", nullable = false)
    private Long requiredDocumentId;

    @Nationalized
    @Column(name = "nature", length = 200, nullable = false)
    private String nature;

    @Column(name = "obligatoire", nullable = false)
    private boolean mandatory = true;
}
