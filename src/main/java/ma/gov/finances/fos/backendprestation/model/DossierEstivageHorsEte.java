package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "dossier_estivage_hors_ete")
public class DossierEstivageHorsEte {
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
    private String centreId;
    private String appartementId;
    private String montantTotal;
    private String dateDepart;
    private String dateEntree;
    private String serviceNettoyage;
    private Integer nbPersonnes;
    private LocalDate dateRef;
    private LocalDate dateNaissance;
    private LocalDate dateRecrutement;
    private Integer anneeDernierBenefice;
    private String actifRetraite;
    private String telephone;
    private String email;
    private String rib;
    private String cheminJustificatifRejet;
    private String justifPaiement;
    private String extourneRefOv;
    private String extourneRib;
    private Double montantVire;
    private String scanFacturesDocument;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String adresse;

    private String refOv;

    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("dossier") // Ignorer la relation inverse
    private List<HistoriqueDossierEstivageHorsEte> historique;
    @PrePersist
    public void prePersist() {
        dateCreation = new Date();
        dernierStatut = "ENVOYE";
    }


}