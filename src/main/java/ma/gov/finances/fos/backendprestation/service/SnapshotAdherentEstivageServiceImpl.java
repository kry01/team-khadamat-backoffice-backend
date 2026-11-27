package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.SnapshotAdherentEstivage;
import ma.gov.finances.fos.backendprestation.repository.SnapshotAdherentEstivageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SnapshotAdherentEstivageServiceImpl implements SnapshotAdherentEstivageService {
    private final SnapshotAdherentEstivageRepository snapshotAdherentEstivageRepository;

    public SnapshotAdherentEstivageServiceImpl(SnapshotAdherentEstivageRepository snapshotAdherentEstivageRepository) {
        this.snapshotAdherentEstivageRepository = snapshotAdherentEstivageRepository;
    }

    @Override
    public List<SnapshotAdherentEstivage> getAllSnapshotAdherentEstivages() {
        return snapshotAdherentEstivageRepository.findAll();
    }

    @Override
    public SnapshotAdherentEstivage getSnapshotAdherentEstivageById(Long id) throws ElementNotFoundException {
        return snapshotAdherentEstivageRepository.findById(id)
                .orElseThrow(() -> new ElementNotFoundException("Aucun snapshotAdherentEstivage n'a été trouvé"));
    }

    @Override
    public SnapshotAdherentEstivage updateSnapshotAdherentEstivage(Long id, SnapshotAdherentEstivage snapshotAdherentEstivage) throws ElementNotFoundException {
        getSnapshotAdherentEstivageById(id);
        snapshotAdherentEstivage.setId(id);
        return snapshotAdherentEstivageRepository.save(snapshotAdherentEstivage);
    }

    @Override
    public SnapshotAdherentEstivage saveSnapshotAdherentEstivage(SnapshotAdherentEstivage snapshotAdherentEstivage) {
        return snapshotAdherentEstivageRepository.save(snapshotAdherentEstivage);
    }

    @Override
    public void deleteSnapshotAdherentEstivageById(Long id) {
        snapshotAdherentEstivageRepository.deleteById(id);
    }

    @Override
    public SnapshotAdherentEstivage getSnapshotAdherentEstivageByMatricule(Integer matricule) {
        return snapshotAdherentEstivageRepository.findSnapshotAdherentEstivageByMatricule(matricule);
    }
}
