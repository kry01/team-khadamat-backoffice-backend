package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretContrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PretContratRepository extends JpaRepository<PretContrat, Long> {
    Optional<PretContrat> findByRequestId(Long requestId);
}
