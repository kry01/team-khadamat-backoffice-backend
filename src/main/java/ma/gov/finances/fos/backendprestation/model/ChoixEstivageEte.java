package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ChoixEstivageEte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private DossierEstivageEte dossier;

    @ManyToOne
    private CentreEstivage centre;

    @ManyToOne
    private Facture facture;  // Pour les choix de type facture

    private Integer numeroPriorite;  // 1 = priorité la plus haute
    private String typeChoix;  // CENTRE ou FACTURE
    private String statut;  // EN_ATTENTE, SELECTIONNE, REFUSE

//    @ManyToOne
//    private Periode periodeSouhaitee;

    @PrePersist
    public void prePersist() {
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }
}