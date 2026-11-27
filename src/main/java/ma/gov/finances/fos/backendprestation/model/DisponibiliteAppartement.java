package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class DisponibiliteAppartement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Appartement appartement;
    private LocalDate dateDebut;
    private LocalDate dateFin;


}
