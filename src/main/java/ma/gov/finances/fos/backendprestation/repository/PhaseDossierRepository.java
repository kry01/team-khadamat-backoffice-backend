package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.PhaseDossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhaseDossierRepository extends JpaRepository<PhaseDossier,Long> {
    List<PhaseDossier> findByStatut(String statut);
    long countByStatut(String statut);


    PhaseDossier findPhaseDossierByCode(String code);
}
