package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretChargePrestation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretChargePrestationRepository extends JpaRepository<PretChargePrestation, Long> {
    List<PretChargePrestation> findByVersionIdOrderByIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
