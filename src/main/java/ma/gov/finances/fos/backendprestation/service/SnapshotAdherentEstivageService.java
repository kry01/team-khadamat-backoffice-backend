package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.SnapshotAdherentEstivage;

import java.util.List;

public interface SnapshotAdherentEstivageService {
    List<SnapshotAdherentEstivage> getAllSnapshotAdherentEstivages();
    SnapshotAdherentEstivage getSnapshotAdherentEstivageById(Long id) throws ElementNotFoundException;
    SnapshotAdherentEstivage updateSnapshotAdherentEstivage(Long id, SnapshotAdherentEstivage snapshotAdherentEstivage) throws ElementNotFoundException;
    SnapshotAdherentEstivage saveSnapshotAdherentEstivage(SnapshotAdherentEstivage snapshotAdherentEstivage);
    void deleteSnapshotAdherentEstivageById(Long id);

    SnapshotAdherentEstivage getSnapshotAdherentEstivageByMatricule(Integer matricule);
}
