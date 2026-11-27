package ma.gov.finances.fos.backendprestation.service;

import org.springframework.core.io.Resource;

import java.io.IOException;

public interface ScanDocumentStorage {

    Resource charger(String sousDossier, String nomFichier) throws IOException;

    // Compatibilité : le code existant (DossierEstivageEte) continue de marcher
    default Resource charger(String nomFichier) throws IOException {
        return charger("scan-documents", nomFichier);
    }
}