package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageHorsEte;

import java.util.List;

public interface DossierEstivageHorsEteService {

    List<DossierEstivageHorsEte> getAllDossierEstivageHorsEtes();
    DossierEstivageHorsEte getDossierEstivageHorsEteById(Long id) throws ElementNotFoundException;
    List<DossierEstivageHorsEte> getDossierEstivageHorsEtesByAdherent(Integer matricule);


}
