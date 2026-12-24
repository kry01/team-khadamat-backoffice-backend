package ma.gov.finances.fos.backendprestation.pret.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Data
@Table(name = "pret_prestation", schema = "dbo")
public class PretPrestation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    /** Libellé statique du modèle (template) utilisé lors de la création — aucun lien dynamique. */
    @Nationalized
    @Column(name = "modele_type_libelle", length = 160)
    private String templateLabel;

    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    @Nationalized
    @Column(name = "libelle", length = 200, nullable = false)
    private String label;

    @Nationalized
    @Column(name = "libelle_ar", length = 200)
    private String labelAr;

    @Nationalized
    @Column(name = "accroche", length = 300)
    private String tagline;

    @Nationalized
    @Column(name = "accroche_ar", length = 300)
    private String taglineAr;

    @Nationalized
    @Column(name = "description", length = 2000)
    private String description;

    @Nationalized
    @Column(name = "description_ar", length = 2000)
    private String descriptionAr;

    @Column(name = "icone", length = 40, nullable = false)
    private String icon = "wallet";

    @Column(name = "couleur", length = 30, nullable = false)
    private String color = "pink";

    @Nationalized
    @Column(name = "badge", length = 80)
    private String badge;

    @Nationalized
    @Column(name = "badge_ar", length = 80)
    private String badgeAr;

    @Column(name = "ordre_affichage", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "actif", nullable = false)
    private boolean active = true;

    /** Code de la structure métier (référentiel STRUCTURE_METIER) chargée du traitement et du suivi. */
    @Column(name = "structure_code", length = 60)
    private String structureCode;

    /** Préfixe de numérotation automatique des dossiers (ex: PS, PL). */
    @Column(name = "prefixe_dossier", length = 20)
    private String dossierPrefix;

    /** Numéro de départ de la séquence de numérotation (reprise ancien système, >= 1). */
    @Column(name = "numero_depart_dossier")
    private Integer dossierStartNumber = 1;

    /** Dernier numéro séquentiel attribué définitivement pour cette prestation (jamais réutilisé). */
    @Column(name = "dernier_numero_dossier")
    private Integer dossierLastSequence;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime createdAtUtc = LocalDateTime.now(ZoneOffset.UTC);
}
