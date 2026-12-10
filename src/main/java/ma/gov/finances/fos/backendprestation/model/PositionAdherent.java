package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class PositionAdherent {
    @Id
    private Long pos;
    private String type;
    private String position;
    private boolean droit;
    private boolean droitAdhesion;
    private String positionsap;
    private Boolean prcteprime;
    private String typeDetail;
}
