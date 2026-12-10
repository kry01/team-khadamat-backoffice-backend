package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretEtapeParcoursFront;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretEtapeParcoursFrontRepository extends JpaRepository<PretEtapeParcoursFront, Long> {
    List<PretEtapeParcoursFront> findByVersionIdOrderByStepOrderAscIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
