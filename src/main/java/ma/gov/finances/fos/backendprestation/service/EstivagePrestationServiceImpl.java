package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;
import ma.gov.finances.fos.backendprestation.repository.EstivagePrestationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class EstivagePrestationServiceImpl implements EstivagePrestationService{
    private final EstivagePrestationRepository estivagePrestationRepository;

    public EstivagePrestationServiceImpl(EstivagePrestationRepository estivagePrestationRepository) {
        this.estivagePrestationRepository =estivagePrestationRepository;
    }

    @Override
    public List<EstivagePrestation> getAllEstivagePrestations() {
        return estivagePrestationRepository.findAll();
    }

    @Override
    public EstivagePrestation getEstivagePrestation(Long id) {
        return estivagePrestationRepository.findById(id).get();
    }

    @Override
    public EstivagePrestation getEstivagePrestationByTemplate(Long id) {
        return estivagePrestationRepository.findEstivagePrestationByTemplatePrestationId(id);
    }

    @Override
    public EstivagePrestation saveEstivagePrestation(EstivagePrestation estivagePrestation) {
        return estivagePrestationRepository.save(estivagePrestation);
    }

    @Override
    public EstivagePrestation updateEstivagePrestation(Long id, EstivagePrestation estivagePrestation) {
        getEstivagePrestation(id);
        estivagePrestation.setId(id);
        return estivagePrestationRepository.save(estivagePrestation);
    }

    @Override
    public void deleteEstivagePrestation(Long id) {
        estivagePrestationRepository.deleteById(id);
    }
}
