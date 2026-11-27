package ma.gov.finances.fos.backendprestation.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "historique_demande_subvention_pc")
public class HistoriqueDemandeSubventionPc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String statut;
    private String motif;
    private String utilisateur;
    private LocalDateTime dateAction;

    @ManyToOne
    @JsonIgnoreProperties("historique")
    private DemandeSubventionPc demande;

    @PrePersist
    public void prePersist() {
        dateAction = LocalDateTime.now();
    }
}