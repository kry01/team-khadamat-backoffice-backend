package ma.gov.finances.fos.backendprestation.repository;


import ma.gov.finances.fos.backendprestation.model.FactureEstivageScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface FactureEstivageScanRepository extends JpaRepository<FactureEstivageScan, Long> {

    List<FactureEstivageScan> findByDossierIdOrderByOrdreAsc(Long dossierId);

    void deleteByDossierId(Long dossierId);

    List<FactureEstivageScan> findByDossierIdAndValideTrueOrderByOrdreAsc(Long id);
}