package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
    @Column(columnDefinition = "NVARCHAR(255)")
    private String email;
    @Column(length = 24)
    private String rib;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String adresse;
    private String nom_adherent;
    private String prenom_adherent;
    @Column(length = 20)
    private String service;
    @Column(length = 15)
    private String direction;
    private String situation_famille;
    private String genre;
    private LocalDate date_naissance;
    private LocalDate date_adhesion;
    private LocalDate date_entree;
    @Column(length = 2)
    private String echelle;
    @Column(length = 2)
    private String echelon;
    private Boolean aDroitAaccesAprestation;
    @ManyToOne
    private PositionAdherent position;
    private Long numadh;
    @Column(length = 10)
    private String pension;
    @Column(length = 4)
    private String imputation;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String nom_ar;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String prenom_ar;
    private LocalDate date_recrutement;
    private LocalDate date_integration;
    private String type_recrutement;
    private LocalDate date_retraite;
    private LocalDate date_deces;
    private String code_grade;
    private String statut_rib;
    private LocalDate rib_date_validation;
    private LocalDate date_finadhesion;
    @Column(length = 5)
    private String code_residence;
    private LocalDate date_position_admin;
    @Column(length = 3)
    private String code_position_stat;
    private LocalDate date_position_stat;
    private LocalDateTime date_heure_saisie;
    @Column(length = 5)
    private String code_lt;
    @Column(length = 5)
    private String carte;
    private String ordre;
    private String nom_poste;
    private String ip_poste;
    private String categorie_position;
    private String fonction;
}
