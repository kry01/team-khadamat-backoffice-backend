package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class StatutDossierEstivage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private DossierEstivageEte dossierEstivageEte;
    private String statut;
    private LocalDate dateModification;
    private String gestionnaire;
}
