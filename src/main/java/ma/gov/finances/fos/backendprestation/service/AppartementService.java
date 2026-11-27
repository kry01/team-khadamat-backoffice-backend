package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Appartement;

import java.util.List;

public interface AppartementService {
    List<Appartement> getAllAppartements();
    List<Appartement> getAllAppartementsByCentre(Long id);

    List<Appartement> getAllAppartementsByCentreAndDispo(Long id);

    Appartement getAppartementById(Long id) throws ElementNotFoundException;
    Appartement updateAppartement(Long id, Appartement appartement) throws ElementNotFoundException;
    Appartement saveAppartement(Appartement appartement);
    void deleteAppartementById(Long id);


}
