package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Adherent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private Integer matricule;
    @Column
    private String nom_prenom_adherent;
    @Column
    private String cin;
    @Column
    private String gsm;
    @Column
    private String email;
    @Column
    private String rib;
    @Column
    private String type;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String adresse;
    private String nom_adherent;
    private String prenom_adherent;
    private String service;
    private String ville;
    private String region;
    private String lieu_travail;
    private String direction;
    private String situation_famille;
    private String genre;
    private LocalDate date_naissance;
    private LocalDate date_adhesion;
    private LocalDate date_entree;
    private Integer echelle;
    private Integer echelon;
    private String grade;
    @ManyToOne
    private PositionAdherent position;
//    @OneToOne
//    private SituationAdherent situationAdherent;

}
