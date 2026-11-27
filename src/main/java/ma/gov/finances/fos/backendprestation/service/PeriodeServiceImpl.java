package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Periode;
import ma.gov.finances.fos.backendprestation.repository.PeriodeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class PeriodeServiceImpl implements PeriodeService{
    private final PeriodeRepository periodeRepository;

    public PeriodeServiceImpl(PeriodeRepository periodeRepository) {
        this.periodeRepository = periodeRepository;
    }

    @Override
    public List<Periode> getAllPeriodes() {
        return periodeRepository.findAll();
    }

    @Override
    public Periode getPeriodeById(Long id) throws ElementNotFoundException {
        return periodeRepository.findById(id)
                .orElseThrow(()->new ElementNotFoundException("Aucun periode n'a été trouvé"));
    }

    @Override
    public Periode updatePeriode(Long id, Periode periode) throws ElementNotFoundException {
        getPeriodeById(id);
        periode.setId(id);
        return periodeRepository.save(periode);
    }

    @Override
    public Periode savePeriode(Periode periode) {
        return periodeRepository.save(periode);
    }

    @Override
    public void deletePeriodeById(Long id) {
        periodeRepository.deleteById(id);
    }

    @Override
    public List<Periode> getAllPeriodesByTypeLogement(String typeLogement) {
        System.out.println("here");
        return periodeRepository.findPeriodesByTypeLogement(typeLogement);
    }
}
