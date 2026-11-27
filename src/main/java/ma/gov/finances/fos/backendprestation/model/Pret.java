package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "Pret")
public class Pret {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private  String codePrefixe;
    @Column
    private String type;
    @Column
    private String titre;
    @Column
    private String description;
    @Column
    private Date dateDebut;
    @Column
    private Date dateFin;
    @Column
    private Date dateActivation;
    @Column
    private boolean actif;
    @Column
    private Integer annee;
    @Column
    private double taux;
    @Column
    private double montantMin;
    @Column
    private double montantMax;
    @Column
    private int pas;
    @Column
    private double frais;
    @Column
    private Integer echeanceMin;
    @Column
    private Integer echeanceMax;
    @Column
    private String periodicite;
    @ManyToOne
    private TemplatePrestation templatePrestation;
    @Column
    private Long prochainNumero = 1L;
}
