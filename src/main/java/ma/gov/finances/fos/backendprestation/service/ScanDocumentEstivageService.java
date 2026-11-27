package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.dto.FactureEstivageScanDTO;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ScanDocumentEstivageService {
    @Transactional
    DossierEstivageEte soumettreScanDocuments(Long dossierId, String facturesJson, MultipartFile file);

    List<FactureEstivageScanDTO> getFactureScanByDossier(Long dossierId);

    DossierEstivageEte rejeterPourRescan(Long id, String motif, String auteur) throws ElementNotFoundException;

    DossierEstivageEte rejetDefinitif(Long id, String motif, String auteur) throws ElementNotFoundException;

    DossierEstivageEte validerFacturationDossier(Long id, String auteur) throws ElementNotFoundException;

    @Transactional
    List<FactureEstivageScanDTO> modifierFacturesScan(Long dossierId, List<FactureEstivageScanDTO> facturesModifiees, String auteur) throws ElementNotFoundException;
}
