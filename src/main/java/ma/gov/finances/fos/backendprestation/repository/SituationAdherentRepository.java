package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.SituationAdherent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SituationAdherentRepository extends JpaRepository<SituationAdherent,Long> {
    SituationAdherent findSituationAdherentByMatricule(Integer matricule);
}
