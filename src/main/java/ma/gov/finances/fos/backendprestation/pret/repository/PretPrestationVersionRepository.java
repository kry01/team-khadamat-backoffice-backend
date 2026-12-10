package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretPrestationVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretPrestationVersionRepository extends JpaRepository<PretPrestationVersion, Long> {
    List<PretPrestationVersion> findByPrestationIdOrderByIdDesc(Long prestationId);
    boolean existsByPrestationIdAndVersionNumberIgnoreCase(Long prestationId, String versionNumber);
    void deleteByPrestationId(Long prestationId);
}
