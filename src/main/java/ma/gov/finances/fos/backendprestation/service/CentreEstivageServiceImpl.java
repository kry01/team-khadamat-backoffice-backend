
package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.CentreEstivage;
import ma.gov.finances.fos.backendprestation.repository.CentreEstivageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CentreEstivageServiceImpl implements CentreEstivageService{
    private final CentreEstivageRepository centreEstivageRepository;

    public CentreEstivageServiceImpl(CentreEstivageRepository centreEstivageRepository) {
        this.centreEstivageRepository = centreEstivageRepository;
    }

    @Override
    public List<CentreEstivage> getAllCentreEstivages() {
        return centreEstivageRepository.findAll();
    }

    @Override
    public CentreEstivage getCentreEstivage(Long id) {
        return centreEstivageRepository.findById(id).get();
    }

    @Override
    public CentreEstivage saveCentreEstivage(CentreEstivage centreEstivage) {
        return centreEstivageRepository.save(centreEstivage);
    }

    @Override
    public CentreEstivage updateCentreEstivage(Long id, CentreEstivage centreEstivage) {
        getCentreEstivage(id);
        centreEstivage.setId(id);
        return centreEstivageRepository.save(centreEstivage);
    }

    @Override
    public void deleteCentreEstivage(Long id) {
        centreEstivageRepository.deleteById(id);
    }

    @Override
    public List<CentreEstivage> getCentresDisponibles() {
        return centreEstivageRepository.findCentreEstivagesByDisponible(true);
    }

    @Override
    public List<CentreEstivage> getByVille(String ville) {
        return centreEstivageRepository.findCentreEstivagesByVille(ville);
    }

    @Override
    public List<CentreEstivage> getByRegion(String region) {
        return centreEstivageRepository.findCentreEstivagesByRegion(region);
    }
}

