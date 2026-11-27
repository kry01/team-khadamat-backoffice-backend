package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dossier_id")
    private DossierEstivageEte dossier;

    @ManyToOne
    @JoinColumn(name = "appartement_id")
    private Appartement appartement;

    @ManyToOne
    @JoinColumn(name = "periode_id")
    private Periode periode;

    @Column(nullable = false)
    private Integer nbPlaces;

    private boolean serviceNettoyage;

    private double montantServiceNettoyage;

    private double montantTotal;

    @Column(nullable = false)
    private String statut; // EN_ATTENTE, CONFIRMEE, ANNULEE, PAYEE

    private LocalDateTime dateReservation;

    private LocalDateTime dateConfirmation;

    @PrePersist
    protected void onCreate() {
        dateReservation = LocalDateTime.now();
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }
}