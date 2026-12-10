package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_demande_motif_rejet", schema = "dbo")
public class PretDemandeMotifRejet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @Column(name = "motif_id", nullable = false)
    private Long reasonId;

    @Nationalized
    @Column(name = "commentaire", length = 1000)
    private String comment;

    @Column(name = "date_saisie", nullable = false)
    private LocalDateTime recordedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
