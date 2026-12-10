package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretOptionRemboursement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretOptionRemboursementRepository extends JpaRepository<PretOptionRemboursement, Long> {
    List<PretOptionRemboursement> findByVersionIdOrderByIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
