package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;

import java.util.List;

public interface EstivagePrestationService {
    List<EstivagePrestation> getAllEstivagePrestations();
    EstivagePrestation getEstivagePrestation(Long id);
    EstivagePrestation getEstivagePrestationByTemplate(Long id);
    EstivagePrestation saveEstivagePrestation(EstivagePrestation estivagePrestation);
    EstivagePrestation updateEstivagePrestation(Long id,EstivagePrestation estivagePrestation);
    void deleteEstivagePrestation(Long id);
}
