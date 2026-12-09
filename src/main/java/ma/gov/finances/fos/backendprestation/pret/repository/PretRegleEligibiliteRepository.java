package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretRegleEligibilite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretRegleEligibiliteRepository extends JpaRepository<PretRegleEligibilite, Long> {
    List<PretRegleEligibilite> findByVersionIdOrderByDisplayOrderAscIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
