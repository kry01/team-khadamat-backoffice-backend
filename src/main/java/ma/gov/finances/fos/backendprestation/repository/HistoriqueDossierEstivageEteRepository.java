package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.HistoriqueDossierEstivageEte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoriqueDossierEstivageEteRepository extends JpaRepository<HistoriqueDossierEstivageEte,Long> {
}
