package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReservationDTO {
    private Long id;
    private Long dossierId;
    private Long appartementId;
    private Long periodeId;
    private Integer nbPlaces;
    private boolean serviceNettoyage;
    private double montantServiceNettoyage;
    private double montantTotal;
    private String statut;
    private LocalDateTime dateReservation;
    private LocalDateTime dateConfirmation;
}