package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.StatutDossierEstivage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatutDossierEstivageRepository extends JpaRepository<StatutDossierEstivage,Long> {
}
