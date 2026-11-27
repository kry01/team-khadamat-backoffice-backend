package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;


@Entity
@Data
public class HistoriqueDossierEstivageEte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private DossierEstivageEte dossier;
    private Date dateModif;
    private String numeroDossier;
    private String statut;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String detail;
    private String auteur;
}
