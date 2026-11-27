package ma.gov.finances.fos.backendprestation.repository;

import jakarta.persistence.LockModeType;
import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstivagePrestationRepository extends JpaRepository<EstivagePrestation,Long> {
    EstivagePrestation findEstivagePrestationByTemplatePrestationId(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM EstivagePrestation p WHERE p.id = :id")
    Optional<EstivagePrestation> findByIdWithLock(@Param("id") Long id);
}
