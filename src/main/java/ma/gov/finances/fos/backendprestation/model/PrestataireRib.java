package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "prestataires_rib")
@Data
public class PrestataireRib {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String matricule;
    private String dossier;
    private String prestation;
    private String prestataire;
    private String typePrestataire;
    private String rib;
    private String statutRib;
    private String documentRib;
    private String cheminDocumentRib;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String nomPoste;
    private LocalDateTime dateHeureSaisie;
    private String utilisateur;
}
