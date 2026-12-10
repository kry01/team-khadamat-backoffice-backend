package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "partenaires")
@Data
public class Partenaire {
    @Id
    private Integer number;
    private String partenaire;
    private BigDecimal seuilImpayes;
    private Integer seuilAgeEnfant;
}
