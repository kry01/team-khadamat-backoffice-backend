package ma.gov.finances.fos.backendprestation.pret.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(
        name = "pret_demande_adherent_snapshot",
        schema = "dbo",
        uniqueConstraints = @UniqueConstraint(name = "uk_pret_demande_adh_snapshot_demande", columnNames = "demande_id")
)
public class PretDemandeAdherentSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "demande_id", nullable = false, unique = true)
    private Long requestId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pret_demande_adh_snapshot_demande"))
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PretDemande demande;

    @Column(name = "adherent_id", nullable = false)
    private Long memberId;

    @Column(name = "matricule")
    private Integer matricule;

    @Nationalized
    @Column(name = "nom", length = 160)
    private String nom;

    @Nationalized
    @Column(name = "prenom", length = 160)
    private String prenom;

    @Nationalized
    @Column(name = "nom_complet", length = 320)
    private String nomComplet;

    @Nationalized
    @Column(name = "nom_ar", length = 255)
    private String nomAr;

    @Nationalized
    @Column(name = "prenom_ar", length = 255)
    private String prenomAr;

    @Column(name = "cin", length = 40)
    private String cin;

    @Column(name = "population", length = 30)
    private String population;

    @Nationalized
    @Column(name = "statut_administratif", length = 40)
    private String statutAdministratif;

    @Column(name = "echelle", length = 20)
    private String echelle;

    @Column(name = "grade_num")
    private Integer gradeNum;

    @Column(name = "echelon", length = 20)
    private String echelon;

    @Column(name = "rib", length = 24)
    private String rib;

    @Column(name = "statut_rib", length = 40)
    private String statutRib;

    @Nationalized
    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "gsm", length = 40)
    private String gsm;

    @Nationalized
    @Column(name = "adresse", columnDefinition = "NVARCHAR(MAX)")
    private String adresse;

    @Column(name = "direction", length = 60)
    private String direction;

    @Column(name = "service", length = 60)
    private String service;

    @Nationalized
    @Column(name = "fonction", length = 160)
    private String fonction;

    @Nationalized
    @Column(name = "situation_famille", length = 60)
    private String situationFamille;

    @Column(name = "genre", length = 30)
    private String genre;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(name = "date_recrutement")
    private LocalDate dateRecrutement;

    @Column(name = "date_retraite")
    private LocalDate dateRetraite;

    @Column(name = "date_adhesion")
    private LocalDate dateAdhesion;

    @Column(name = "quotite_cessible", precision = 18, scale = 2)
    private BigDecimal quotiteCessible;

    @Column(name = "date_capture", nullable = false)
    private LocalDateTime capturedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
