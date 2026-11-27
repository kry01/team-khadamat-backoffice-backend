package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.CentreEstivage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CentreEstivageRepository extends JpaRepository<CentreEstivage,Long> {
    List<CentreEstivage> findCentreEstivagesByDisponible(boolean disponible);
    List<CentreEstivage> findCentreEstivagesByVille(String ville);
    List<CentreEstivage> findCentreEstivagesByRegion(String region);
    List<CentreEstivage> findByDisponible(boolean disponible);

}
