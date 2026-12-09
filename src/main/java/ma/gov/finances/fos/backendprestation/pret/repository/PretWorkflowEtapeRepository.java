package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretWorkflowEtape;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretWorkflowEtapeRepository extends JpaRepository<PretWorkflowEtape, Long> {
    List<PretWorkflowEtape> findByVersionIdOrderByStepOrderAscIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
