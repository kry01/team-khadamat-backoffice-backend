package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.DisponibiliteAppartement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DisponibiliteAppartementRepository extends JpaRepository<DisponibiliteAppartement,Long> {

    // Récupérer par centre
    @Query("SELECT d FROM DisponibiliteAppartement d WHERE d.appartement.centreEstivage.id = :centreId")
    List<DisponibiliteAppartement> findByAppartement_CentreEstivageId(@Param("centreId") Long centreId);

    // Récupérer par appartement
    List<DisponibiliteAppartement> findByAppartementId(Long appartementId);

    // Vérifier la disponibilité
    @Query("SELECT d FROM DisponibiliteAppartement d WHERE d.appartement.id = :appartementId AND d.dateFin >= :dateDebut AND d.dateDebut <= :dateFin")
    List<DisponibiliteAppartement> findByAppartementIdAndDateFinGreaterThanEqualAndDateDebutLessThanEqual(
            @Param("appartementId") Long appartementId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );

    // Récupérer les disponibilités futures
    List<DisponibiliteAppartement> findByDateFinGreaterThanEqual(LocalDate date);

    // Récupérer les disponibilités par période
    @Query("SELECT d FROM DisponibiliteAppartement d WHERE d.dateDebut <= :dateFin AND d.dateFin >= :dateDebut")
    List<DisponibiliteAppartement> findDisponibilitesByPeriode(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );
}
