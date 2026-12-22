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
@Table(name = "pret_demande_motif_rejet", schema = "dbo")
public class PretDemandeMotifRejet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_motif_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "motif_id", nullable = false)
    private Long reasonId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motif_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_motif_motif"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretMotifRejet motifRejet;

    @Nationalized
    @Column(name = "commentaire", length = 1000)
    private String comment;

    @Column(name = "date_saisie", nullable = false)
    private LocalDateTime recordedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
