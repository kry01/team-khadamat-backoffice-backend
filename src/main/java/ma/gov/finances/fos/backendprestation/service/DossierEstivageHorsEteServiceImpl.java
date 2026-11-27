package ma.gov.finances.fos.backendprestation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageHorsEte;
import ma.gov.finances.fos.backendprestation.repository.DossierEstivageHorsEteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j

public class DossierEstivageHorsEteServiceImpl implements DossierEstivageHorsEteService{

    private final DossierEstivageHorsEteRepository dossierEstivageHorsEteRepository;

    @Override
    public List<DossierEstivageHorsEte> getAllDossierEstivageHorsEtes() {
        return dossierEstivageHorsEteRepository.findAll();
    }

    @Override
    public List<DossierEstivageHorsEte> getDossierEstivageHorsEtesByAdherent(Integer matricule) {
        return dossierEstivageHorsEteRepository.findDossierEstivageHorsEtesByMatricule(matricule);
    }

    @Override
    public DossierEstivageHorsEte getDossierEstivageHorsEteById(Long id) throws ElementNotFoundException {
        return dossierEstivageHorsEteRepository.findById(id)
                .orElseThrow(() -> new ElementNotFoundException("Dossier estivage hors été non trouvé pour l'id : " + id));
    }
}
