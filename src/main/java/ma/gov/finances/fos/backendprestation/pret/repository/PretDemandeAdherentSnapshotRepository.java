package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDemandeAdherentSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PretDemandeAdherentSnapshotRepository extends JpaRepository<PretDemandeAdherentSnapshot, Long> {
    Optional<PretDemandeAdherentSnapshot> findByRequestId(Long requestId);
}
