package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.dto.GenerationOvSubventionPcRequest;
import ma.gov.finances.fos.backendprestation.dto.ResultatOvSubventionPcDTO;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;
import ma.gov.finances.fos.backendprestation.service.OvSubventionPcService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/** Ordres de virement de la prestation Subvention PC/Tablette. */
@RestController
@RequestMapping("/api/subvention-pc/ov")
public class OvSubventionPcController {

    private final OvSubventionPcService service;

    public OvSubventionPcController(OvSubventionPcService service) {
        this.service = service;
    }

    /** Genere l'OV, passe les demandes a VIRE et renvoie de quoi produire le PDF. */
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/generer")
    public ResponseEntity<ResultatOvSubventionPcDTO> generer(
            @RequestBody GenerationOvSubventionPcRequest requete) throws CantProceedException {
        return ResponseEntity.ok(service.genererOv(requete));
    }

    /** Recoit le PDF et le UNL produits par le navigateur et les ecrit dans C:/upload. */
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @PostMapping(value = "/{id}/fichiers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OrdreVirementUnl> enregistrerFichiers(
            @PathVariable UUID id,
            @RequestPart(value = "fichierOV", required = false) MultipartFile fichierOV,
            @RequestPart(value = "fichierUNL", required = false) MultipartFile fichierUNL)
            throws CantProceedException {
        return ResponseEntity.ok(service.enregistrerFichiers(id, fichierOV, fichierUNL));
    }

    /** Consultation : type = "ov" (PDF) ou "unl". ?telecharger=true pour forcer le telechargement. */
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @GetMapping("/{id}/fichiers/{type}")
    public ResponseEntity<Resource> consulterFichier(
            @PathVariable UUID id,
            @PathVariable String type,
            @RequestParam(defaultValue = "false") boolean telecharger) throws CantProceedException {

        Resource fichier = service.chargerFichier(id, type);
        MediaType contentType = "unl".equalsIgnoreCase(type)
                ? MediaType.TEXT_PLAIN
                : MediaType.APPLICATION_PDF;
        String disposition = (telecharger ? "attachment" : "inline")
                + "; filename=\"" + fichier.getFilename() + "\"";

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .body(fichier);
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @GetMapping("/anciens")
    public ResponseEntity<List<OrdreVirementUnl>> anciens(
            @RequestParam(required = false) Integer annee) {
        return ResponseEntity.ok(service.anciensOrdres(annee));
    }
}