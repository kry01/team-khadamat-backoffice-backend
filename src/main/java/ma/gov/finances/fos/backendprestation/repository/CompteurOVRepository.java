package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.CompteurOV;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompteurOVRepository extends JpaRepository<CompteurOV, String> {
    CompteurOV findCompteurOVByType(String type);
}