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
@Table(name = "pret_demande_consentement", schema = "dbo")
public class PretDemandeConsentement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_consentement_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "type", length = 60, nullable = false)
    private String consentType;

    @Column(name = "accepte", nullable = false)
    private boolean accepted;

    @Column(name = "date_accord", nullable = false)
    private LocalDateTime acceptedAtUtc = LocalDateTime.now(ZoneOffset.UTC);

    @Nationalized
    @Column(name = "texte_version", length = 2000, nullable = false)
    private String consentText;
}
