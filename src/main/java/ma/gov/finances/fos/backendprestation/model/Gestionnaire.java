package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "gestionnaires")
public class Gestionnaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Profil profil;

    private String email;

    @Column(name = "structure_code", length = 60)
    private String structureCode;

    /** Niveau d'intervention pour les gestionnaires métier (1 = Instruction / validation individuelle, 2 = Supervision / transmission DAF). */
    @Column(name = "niveau_intervention")
    private Integer niveauIntervention;

    private boolean actif = true;

    private LocalDateTime derniereConnexion;

    private LocalDateTime dateCreation;

    private LocalDateTime dateModification;
    private Integer tentativesEchec;
    private LocalDateTime verrouJusqua;

    // Constructeurs
    public Gestionnaire() {
        this.dateCreation = LocalDateTime.now();
    }

    public Gestionnaire(String matricule, String nom, String prenom,
                        String username, String password, Profil profil) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.username = username;
        this.password = password;
        this.profil = profil;
        this.dateCreation = LocalDateTime.now();
        this.actif = true;
    }

}
