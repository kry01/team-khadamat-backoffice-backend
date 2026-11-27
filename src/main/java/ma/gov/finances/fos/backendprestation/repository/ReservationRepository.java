package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Find by dossier
    List<Reservation> findByDossierId(Long dossierId);

    // Find by appartement
    List<Reservation> findByAppartementId(Long appartementId);

    // Find by periode
    List<Reservation> findByPeriodeId(Long periodeId);

    // Find by statut
    List<Reservation> findByStatut(String statut);

    // Check if appartement is already reserved for a specific periode
    boolean existsByAppartementIdAndPeriodeIdAndStatutNotIn(
            Long appartementId,
            Long periodeId,
            List<String> statutExclu
    );

    // Find reservations for a specific centre and periode
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.appartement.centreEstivage.id = :centreId " +
            "AND r.periode.id = :periodeId " +
            "AND r.statut != 'ANNULEE'")
    List<Reservation> findByCentreAndPeriode(
            @Param("centreId") Long centreId,
            @Param("periodeId") Long periodeId
    );

    // Find reservations by date range
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.dateReservation BETWEEN :startDate AND :endDate")
    List<Reservation> findByDateReservationBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Find active reservations for an adherent
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.dossier.matricule = :matricule " +
            "AND r.statut IN ('EN_ATTENTE', 'CONFIRMEE','EN_COURS')")
    List<Reservation> findActiveReservationsByAdherent(@Param("matricule") String matricule);

    // Get total montant for a dossier
    @Query("SELECT SUM(r.montantTotal) FROM Reservation r " +
            "WHERE r.dossier.id = :dossierId")
    Double getTotalMontantByDossier(@Param("dossierId") Long dossierId);

    // Find reservations that need confirmation
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.statut = 'EN_ATTENTE' " +
            "AND r.dateReservation < :dateLimite")
    List<Reservation> findPendingReservationsBefore(@Param("dateLimite") LocalDateTime dateLimite);

    // Dans ReservationRepository.java
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.appartement.centreEstivage.id = :centreId " +
            "AND r.statut = :statut")
    List<Reservation> findByCentreIdAndStatut(@Param("centreId") Long centreId, @Param("statut") String statut);
    // Dans ReservationRepository.java
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.appartement.centreEstivage.id = :centreId " +
            "AND r.statut IN :statuts")
    List<Reservation> findByCentreIdAndStatutIn(@Param("centreId") Long centreId,
                                                @Param("statuts") List<String> statuts);

}