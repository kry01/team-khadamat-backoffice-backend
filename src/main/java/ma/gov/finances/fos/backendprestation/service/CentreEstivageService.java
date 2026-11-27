package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.CentreEstivage;

import java.util.List;

public interface CentreEstivageService {
    List<CentreEstivage> getAllCentreEstivages();
    CentreEstivage getCentreEstivage(Long id);
    CentreEstivage saveCentreEstivage(CentreEstivage centreEstivage);
    CentreEstivage updateCentreEstivage(Long id,CentreEstivage centreEstivage);
    void deleteCentreEstivage(Long id);
    List<CentreEstivage> getCentresDisponibles();
    List<CentreEstivage>getByVille(String ville);
    List<CentreEstivage> getByRegion(String region);

}
