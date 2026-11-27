// PhaseDossier.java
package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data

public class PhaseDossier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String nom;
    private boolean active;
    private String statut;  // EN_ATTENTE, EN_COURS, TERMINEE, BLOQUEE
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String commentaire;

    @PrePersist
    public void prePersist() {
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
        dateDebut = LocalDateTime.now();
    }
}