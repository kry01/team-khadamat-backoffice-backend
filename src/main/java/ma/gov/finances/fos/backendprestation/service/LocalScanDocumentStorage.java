package ma.gov.finances.fos.backendprestation.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
@Service
@ConditionalOnProperty(name = "storage.mode", havingValue = "local", matchIfMissing = true)
public class LocalScanDocumentStorage implements ScanDocumentStorage {

    @Value("${file.upload-dir:C:/upload}")
    private String uploadDir;

    @Override
    public Resource charger(String sousDossier, String nomFichier) throws IOException {
        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path dossier = base.resolve(sousDossier).normalize();
        Path path = dossier.resolve(nomFichier).normalize();

        // protection contre ../ sur le sous-dossier ET sur le nom de fichier
        if (!dossier.startsWith(base) || !path.startsWith(dossier)) {
            throw new SecurityException("Chemin invalide");
        }
        if (!Files.exists(path) || !Files.isReadable(path)) {
            throw new FileNotFoundException(nomFichier);
        }
        return new UrlResource(path.toUri());
    }
}