package ma.gov.finances.fos.backendprestation.controller;

import lombok.RequiredArgsConstructor;
import ma.gov.finances.fos.backendprestation.dto.ReservationDTO;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ReservationDTO>> getAllReservations() {
        List<ReservationDTO> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) throws ElementNotFoundException {
        ReservationDTO reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dossier/{dossierId}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByDossier(@PathVariable Long dossierId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByDossier(dossierId);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/appartement/{appartementId}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByAppartement(@PathVariable Long appartementId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByAppartement(appartementId);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/periode/{periodeId}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByPeriode(@PathVariable Long periodeId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByPeriode(periodeId);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByStatut(@PathVariable String statut) {
        List<ReservationDTO> reservations = reservationService.getReservationsByStatut(statut);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/centre/{centreId}/periode/{periodeId}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByCentreAndPeriode(
            @PathVariable Long centreId,
            @PathVariable Long periodeId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByCentreAndPeriode(centreId, periodeId);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/adherent/{matricule}/actives")
    public ResponseEntity<List<ReservationDTO>> getActiveReservationsByAdherent(@PathVariable String matricule) {
        List<ReservationDTO> reservations = reservationService.getActiveReservationsByAdherent(matricule);
        return ResponseEntity.ok(reservations);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dossier/{dossierId}/total")
    public ResponseEntity<Double> getTotalMontantByDossier(@PathVariable Long dossierId) {
        Double total = reservationService.getTotalMontantByDossier(dossierId);
        return ResponseEntity.ok(total != null ? total : 0.0);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/disponibilite")
    public ResponseEntity<Boolean> checkDisponibilite(
            @RequestParam Long appartementId,
            @RequestParam Long periodeId) {
        boolean disponible = reservationService.isAppartementDisponible(appartementId, periodeId);
        return ResponseEntity.ok(disponible);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/centre/{centreId}/payees")
    public ResponseEntity<List<ReservationDTO>> getReservationsPayeesByCentre(@PathVariable Long centreId) {
        List<ReservationDTO> reservations = reservationService.getReservationsPayeesByCentre(centreId);
        return ResponseEntity.ok(reservations);
    }

}