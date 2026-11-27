package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.BeneficeEstivage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficeEstivageRepository extends JpaRepository<BeneficeEstivage,Long> {
    List<BeneficeEstivage> findBeneficeEstivagesByMatricule(Integer matricule);
}
