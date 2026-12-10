package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretPlageMontant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretPlageMontantRepository extends JpaRepository<PretPlageMontant, Long> {
    List<PretPlageMontant> findByVersionIdOrderByDisplayOrderAscIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
