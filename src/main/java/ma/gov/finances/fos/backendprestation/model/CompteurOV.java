package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class CompteurOV {
    @Id
    private String type; // "OV" ou "UNL"
    private Integer dernierNumero;
    private LocalDate dateMiseAJour;
}