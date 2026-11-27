package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Facture;

import java.util.List;

public interface FactureService {
    List<Facture> getAllFactures();
    Facture getFactureById(Long id) throws ElementNotFoundException;

    List<Facture> getFacturesDisponibles();

    Facture getFactureByCode(String code) ;
    Facture updateFacture(Long id, Facture facture) throws ElementNotFoundException;
    Facture saveFacture(Facture facture);
    void deleteFactureById(Long id);

}
