package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Facture;
import ma.gov.finances.fos.backendprestation.repository.FactureRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class FactureServiceImpl implements FactureService{
    private final FactureRepository factureRepository;

    public FactureServiceImpl(FactureRepository factureRepository) {
        this.factureRepository = factureRepository;
    }

    @Override
    public List<Facture> getAllFactures() {
        return factureRepository.findAll();
    }

    @Override
    public Facture getFactureById(Long id) throws ElementNotFoundException {
        return factureRepository.findById(id)
                .orElseThrow(()->new ElementNotFoundException("Aucun facture n'a été trouvé"));
    }
    @Override
    public List<Facture> getFacturesDisponibles() {
        return factureRepository.findFacturesByActif(true);
    }
    @Override
    public Facture getFactureByCode(String code) {
        return factureRepository.findFactureByCode(code);
    }

    @Override
    public Facture updateFacture(Long id, Facture facture) throws ElementNotFoundException {
        getFactureById(id);
        facture.setId(id);
        return factureRepository.save(facture);
    }

    @Override
    public Facture saveFacture(Facture facture) {
        return factureRepository.save(facture);
    }

    @Override
    public void deleteFactureById(Long id) {
        factureRepository.deleteById(id);
    }
}
