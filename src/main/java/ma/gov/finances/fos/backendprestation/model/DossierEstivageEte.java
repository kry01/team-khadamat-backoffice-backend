package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "dossier_estivage_ete")
public class DossierEstivageEte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String numeroDossier;
    @Column
    private Integer matricule;
    @Column
    private String nomPrenom;
    @Column
    private String nom;
    @Column
    private String prenom;
    @Column
    private Date dateCreation;
    private int annee;
    private String dernierStatut;
    private String motif;
    private Date dateValidation;
    private String adherentId;
    private Integer nbEnfants;
    private double anciennete;
    private LocalDate dateRef;
    private double score;
    private LocalDate dateNaissance;
    private double age;
    private LocalDate dateRecrutement;
    private int nbBenefice;
    private Integer anneeDernierBenefice;
    private String actifRetraite;
    private String telephone;
    private String email;
    private String rib;
    private String cheminJustificatifRejet;
    private String justifPaiement;
    @Column(nullable = false)
    private boolean extourne = false;
    private String extourneRefOv;
    private String extourneRib;
    @Column(name = "extourne_motif", length = 1000)
    private String extourneMotif;

    @Column(name = "extourne_justif")
    private String extourneJustif; // chemin du fichier
    private Double montantVire;
    private String scanFacturesDocument;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String adresse;
    @ManyToOne
    private EstivagePrestation estivagePrestation;

    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("dossier") // Ignorer la relation inverse
    private List<ChoixEstivageEte> choix;

    private String refOv;

    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("dossier") // Ignorer la relation inverse
    private List<HistoriqueDossierEstivageEte> historique;
    @PrePersist
    public void prePersist() {
        dateCreation = new Date();
        dernierStatut = "ENVOYE";
    }


}