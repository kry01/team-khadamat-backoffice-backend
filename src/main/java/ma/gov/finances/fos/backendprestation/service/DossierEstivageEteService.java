package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface DossierEstivageEteService {
    List<DossierEstivageEte> getAllDossierEstivageEtes();

    // Service
    @Transactional(readOnly = true)
    List<DossierEstivageEte> getAllDossierEstivageEtes(Integer annee);

    DossierEstivageEte getDossierEstivageEteById(Long id) throws ElementNotFoundException;
    DossierEstivageEte updateDossierEstivageEte(Long id, DossierEstivageEte dossier) throws ElementNotFoundException;
    DossierEstivageEte saveDossierEstivageEte(DossierEstivageEte dossier) throws ElementNotFoundException, CantProceedException;

    void deleteDossierEstivageEteById(Long id);

    List<DossierEstivageEte> getDossierEstivageEtesByAdherent(Integer matricule);

    Map<String, Object> calculerStatsBenefices(Integer matricule);

    DossierEstivageEte refuserDossierById(Long id,String motif,String auteur) throws ElementNotFoundException;

    DossierEstivageEte annulerDossierPourAdherentById(Long id, String motif) throws ElementNotFoundException, CantProceedException;

    DossierEstivageEte viserDossier(Long id,String auteur) throws ElementNotFoundException;
    DossierEstivageEte getByNumeroDossier(String numero);

    void rejeterSansBenefice(Long id, String motif, MultipartFile fichier,String auteur);

    void rejeterAvecBenefice(Long id, String motif, MultipartFile fichier,String auteur);

    void uploadJustifPaiement(Long id, MultipartFile file);


    DossierEstivageEte extournerDossierEstivageEte(Long id, String motif, MultipartFile justificatif, String auteur)
            throws ElementNotFoundException, IOException;
}
