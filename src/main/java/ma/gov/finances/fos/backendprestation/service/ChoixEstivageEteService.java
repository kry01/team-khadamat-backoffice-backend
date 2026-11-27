package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.ChoixEstivageEte;

import java.util.List;

public interface ChoixEstivageEteService {
    List<ChoixEstivageEte> getAllChoixEstivageEtes();
    ChoixEstivageEte getChoixEstivageEteById(Long id) throws ElementNotFoundException;
    ChoixEstivageEte saveChoixEstivageEte(ChoixEstivageEte choixEstivageEte);
    ChoixEstivageEte updateChoixEstivageEte(Long id, ChoixEstivageEte choixEstivageEte) throws ElementNotFoundException;
    void deleteChoixEstivageEte(Long id);

    List<ChoixEstivageEte> getChoixByDossierId(Long dossierId);

    // Nouvelle méthode pour gérer la création de liste
    void createChoixList(List<ChoixEstivageEte> choixList, Long dossierId);

    // Alternative: accepter une liste directement
    void saveAll(List<ChoixEstivageEte> choixList);
}