package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Appartement;
import ma.gov.finances.fos.backendprestation.repository.AppartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class AppartementServiceImpl implements AppartementService{
    private final AppartementRepository appartementRepository;

    public AppartementServiceImpl(AppartementRepository appartementRepository) {
        this.appartementRepository = appartementRepository;
    }

    @Override
    public List<Appartement> getAllAppartements() {
        return appartementRepository.findAll();
    }

    @Override
    public List<Appartement> getAllAppartementsByCentre(Long id) {
        return appartementRepository.findAppartementsByCentreEstivageId(id);
    }

    @Override
    public List<Appartement> getAllAppartementsByCentreAndDispo(Long id) {
        return appartementRepository.findAppartementsByCentreEstivageIdAndDisponibleTrue(id);
    }


    @Override
    public Appartement getAppartementById(Long id) throws ElementNotFoundException {
        return appartementRepository.findById(id)
                .orElseThrow(()->new ElementNotFoundException("Aucun appartement n'a été trouvé"));
    }

    @Override
    public Appartement updateAppartement(Long id, Appartement appartement) throws ElementNotFoundException {
        getAppartementById(id);
        appartement.setId(id);
        return appartementRepository.save(appartement);
    }

    @Override
    public Appartement saveAppartement(Appartement appartement) {
        return appartementRepository.save(appartement);
    }

    @Override
    public void deleteAppartementById(Long id) {
        appartementRepository.deleteById(id);
    }
}
