package ma.gov.finances.fos.backendprestation.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class FileValidationUtil {

    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 15 Mo

    private static final List<String> EXTENSIONS_AUTORISEES = Arrays.asList("pdf", "jpg", "jpeg", "png");
    private static final List<String> MIME_TYPES_AUTORISES = Arrays.asList(
            "application/pdf", "image/jpeg", "image/png"
    );

    private FileValidationUtil() {
    }

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static void validerFichierFactures(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Aucun fichier n'a été fourni.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ValidationException("Le fichier dépasse la taille maximale autorisée (15 Mo).");
        }

        String nomFichier = file.getOriginalFilename();
        if (nomFichier == null || !nomFichier.contains(".")) {
            throw new ValidationException("Le nom du fichier est invalide.");
        }
        String extension = nomFichier.substring(nomFichier.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSIONS_AUTORISEES.contains(extension)) {
            throw new ValidationException("Extension de fichier non autorisée. Formats acceptés : PDF, JPG, PNG.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !MIME_TYPES_AUTORISES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ValidationException("Type de fichier non autorisé. Formats acceptés : PDF, JPG, PNG.");
        }

        try {
            byte[] entete = new byte[8];
            int lus = file.getInputStream().read(entete);
            if (lus < 4 || !signatureValide(entete, contentType)) {
                throw new ValidationException("Le contenu du fichier ne correspond pas à son extension déclarée.");
            }
        } catch (IOException e) {
            throw new ValidationException("Impossible de lire le contenu du fichier.");
        }
    }

    /**
     * Vérifie les "magic bytes" du fichier pour confirmer sa nature réelle,
     * indépendamment de l'extension ou du Content-Type déclarés par le client.
     */
    private static boolean signatureValide(byte[] entete, String contentType) {
        // PDF : "%PDF"
        if ("application/pdf".equalsIgnoreCase(contentType)) {
            return entete[0] == 0x25 && entete[1] == 0x50 && entete[2] == 0x44 && entete[3] == 0x46;
        }
        // JPEG : 0xFFD8FF
        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            return (entete[0] & 0xFF) == 0xFF && (entete[1] & 0xFF) == 0xD8 && (entete[2] & 0xFF) == 0xFF;
        }
        // PNG : 0x89 50 4E 47 0D 0A 1A 0A
        if ("image/png".equalsIgnoreCase(contentType)) {
            return (entete[0] & 0xFF) == 0x89 && entete[1] == 0x50 && entete[2] == 0x4E && entete[3] == 0x47;
        }
        return false;
    }
}