package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * Demande de subvention pour l'achat d'un PC ou d'une tablette.
 * Champs denormalises au depot, comme DossierEstivageEte.
 */
@Entity
@Data
@Table(name = "demande_subvention_pc")
public class DemandeSubventionPc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String numeroDossier;

    @Column
    private Integer matricule;
    private String justifPaiement;

    private Date dateCreation;
    private int annee;
    private String dernierStatut;
    private String motif;
    private Date dateValidation;

    /* --- Adherent, fige au depot --- */
    private String nomAdherent;
    private String prenomAdherent;
    private String actifRetraite;
    private LocalDate dateNaissance;
    private LocalDate dateRecrutement;
    private String situationFamille;
    private String genre;
    private Integer echelle;
    private String direction;
    private String lieuTravail;
    private String region;
    private String telephone;
    private String email;
    private String rib;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String adresse;

    /**
     * Situation vis-a-vis de la Fondation (circulaire, point 2) :
     * "SAINE" lorsque l'adherent est en regle.
     */
    @Column(length = 20)
    private String situationAdherent;

    /* --- Enfant beneficiaire --- */
    private Long enfantId;
    private String nomEnfant;
    private String prenomEnfant;
    private LocalDate dateNaissanceEnfant;
    private Integer ageEnfant;
    private String codeMassar;

    /**
     * Niveau scolaire retenu : "2BAC" seul ouvre droit a la subvention.
     * Renseigne soit manuellement d'apres l'attestation de scolarite,
     * soit automatiquement par le service Massar.
     */
    @Column(length = 20)
    private String niveauScolaire;

    /** Valeur brute de codeNiveau renvoyee par Massar, pour tracabilite. */
    @Column(length = 50)
    private String codeNiveauBrut;

    /** false = niveau deduit d'un libelle non repertorie, a controler. */
    private Boolean niveauCertain;

    /** Horodatage de la verification du niveau. */
    private LocalDateTime niveauVerifieLe;

    /** Qui a confirme le niveau : nom d'utilisateur, ou "MASSAR". */
    @Column(length = 100)
    private String niveauVerifiePar;

    /** Etablissement figurant sur l'attestation de scolarite. */
    @Column(length = 150)
    private String etablissement;

    /* --- Prestation --- */
    private Double montant;
    private LocalDate dateRef;

    /* --- Pieces scannees --- */
    private String scanFacture;
    private String scanAttestationScolarite;

    /** Montant TTC lu sur la facture : doit etre superieur ou egal a 2000 Dhs. */
    private Double montantFacture;

    /** Date de la facture, pour en verifier le caractere recent. */
    private LocalDate dateFacture;

    /* --- Virement --- */
    private String refOv;
    private Double montantVire;

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("demande")
    private List<HistoriqueDemandeSubventionPc> historique;

    @PrePersist
    public void prePersist() {
        dateCreation = new Date();
        dernierStatut = StatutSubventionPc.ENVOYE;
    }
}