package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})

public class EstivagePrestation  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer maxChoix; // ex: 3
    private boolean paiementEnLigne;
    private String code;
    private String titre;
    private String description;
    private boolean actif;
    @ManyToOne
    private TemplatePrestation templatePrestation;
    @Column
    private Long prochainNumero = 1L;
    @Column
    private  String codePrefixe;
    private LocalDate dateRef;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer maxRejetAdherent;
    private Integer ageAyd;
    @ManyToOne
    private PhaseDossier phase;

}

