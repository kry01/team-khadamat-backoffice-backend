package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.dto.ReservationDTO;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;

import java.util.List;

public interface ReservationService {
     List<ReservationDTO> getAllReservations() ;

    ReservationDTO getReservationById(Long id) throws ElementNotFoundException;
    boolean isAppartementDisponible(Long appartementId, Long periodeId);
    Double getTotalMontantByDossier(Long dossierId);

    List<ReservationDTO> getReservationsByCentreAndPeriode(Long centreId, Long periodeId);

    List<ReservationDTO> getActiveReservationsByAdherent(String matricule);
    List<ReservationDTO> getReservationsByStatut(String statut);
    List<ReservationDTO> getReservationsByPeriode(Long periodeId);
    List<ReservationDTO> getReservationsByAppartement(Long appartementId);
    List<ReservationDTO> getReservationsByDossier(Long dossierId);
    ReservationDTO marquerPayee(Long id) throws ElementNotFoundException, CantProceedException;
    ReservationDTO annulerReservation(Long id, String motif) throws ElementNotFoundException, CantProceedException;
    ReservationDTO confirmerReservation(Long id) throws ElementNotFoundException, CantProceedException;
    void deleteReservation(Long id) throws ElementNotFoundException;
    ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO) throws ElementNotFoundException;
    ReservationDTO createReservation(ReservationDTO reservationDTO) throws ElementNotFoundException, CantProceedException;


    List<ReservationDTO> getReservationsPayeesByCentre(Long centreId);
}
