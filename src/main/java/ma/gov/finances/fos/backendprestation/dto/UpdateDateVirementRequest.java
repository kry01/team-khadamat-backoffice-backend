package ma.gov.finances.fos.backendprestation.dto;


import lombok.Data;
import java.time.LocalDate;

@Data
public class UpdateDateVirementRequest {
    private LocalDate dateVirement;
}