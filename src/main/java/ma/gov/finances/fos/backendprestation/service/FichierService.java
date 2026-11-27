package ma.gov.finances.fos.backendprestation.service;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Paths;

@Component
public class FichierService {

    private final ScanDocumentStorage storage;

    public FichierService(ScanDocumentStorage storage) {
        this.storage = storage;
    }

    public ResponseEntity<Resource> inline(String sousDossier, String nomFichier) {
        if (nomFichier == null || nomFichier.isBlank()) {
            return ResponseEntity.notFound().build();
        }
        try {
            Resource resource = (Resource) storage.charger(sousDossier, nomFichier);

            MediaType mediaType = MediaTypeFactory.getMediaType(nomFichier)
                    .orElse(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.inline()
                                    .filename(Paths.get(nomFichier).getFileName().toString())
                                    .build().toString())
                    .body(resource);

        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}