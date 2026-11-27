package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
public class Dossier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String numeroDossier;
    @Column
    private double montant;
    @Column
    private String statut;
    @Column
    private int nombreEcheances;
    @Column
    private String adherentId;
    @Column
    private String adherentNom;
    @Column
    private Date date;
    @ManyToOne
    private Pret pret;
    @Column
    private boolean isDeleted;
    @Column
    private String codeTemplate;
    @Column
    @JsonFormat(pattern = "dd/MM/yyyy")
    private Date dateDebut;
    @Column
    @JsonFormat(pattern = "dd/MM/yyyy")
    private Date dateFin;
}
