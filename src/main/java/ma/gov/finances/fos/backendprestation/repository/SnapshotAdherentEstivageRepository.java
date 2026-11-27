package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.SnapshotAdherentEstivage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SnapshotAdherentEstivageRepository extends JpaRepository<SnapshotAdherentEstivage,Long> {
    SnapshotAdherentEstivage findSnapshotAdherentEstivageByMatricule(Integer matricule);
}
