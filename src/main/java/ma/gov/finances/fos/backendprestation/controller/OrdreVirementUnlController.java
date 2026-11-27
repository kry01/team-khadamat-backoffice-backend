package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.dto.BeneficiaireVirementDTO;
import ma.gov.finances.fos.backendprestation.dto.GenerationOVRequest;
import ma.gov.finances.fos.backendprestation.dto.UpdateDateVirementRequest;
import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;
import ma.gov.finances.fos.backendprestation.service.OrdreVirementUnlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/ov-unls")
public class OrdreVirementUnlController {

    private final OrdreVirementUnlService ordreVirementUnlService;

    public OrdreVirementUnlController(OrdreVirementUnlService ordreVirementUnlService) {
        this.ordreVirementUnlService = ordreVirementUnlService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping
    public ResponseEntity<List<OrdreVirementUnl>> getAllOrdreVirementUnls() {
        return ResponseEntity.ok(ordreVirementUnlService.getOrdreVirementUnlList());
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/{id}")
    public ResponseEntity<OrdreVirementUnl> getOrdreVirementUnlById(@PathVariable UUID id) {
        OrdreVirementUnl ov = ordreVirementUnlService.getOrdreVirementUnlById(id);
        return ov != null ? ResponseEntity.ok(ov) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/{id}/beneficiaires")
    public ResponseEntity<List<BeneficiaireVirementDTO>> getBeneficiairesOV(@PathVariable UUID id) {
        OrdreVirementUnl ov = ordreVirementUnlService.getOrdreVirementUnlById(id);
        if (ov == null) {
            return ResponseEntity.notFound().build();
        }
        List<BeneficiaireVirementDTO> beneficiaires = ordreVirementUnlService.getBeneficiairesByRef(ov.getRef());
        return ResponseEntity.ok(beneficiaires);
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/generer")
    public ResponseEntity<?> genererOV(@RequestBody GenerationOVRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        try {
            String auteur = jwt.getSubject();
            OrdreVirementUnl ov = ordreVirementUnlService.genererOV(request,auteur);
            return ResponseEntity.ok(ov);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/{id}/date-virement")
    public ResponseEntity<?> updateDateVirement(
            @PathVariable UUID id,
            @RequestBody  UpdateDateVirementRequest request) {
        try {
            OrdreVirementUnl ov = ordreVirementUnlService.updateDateOrdreVirement(id, request.getDateVirement());
            return ResponseEntity.ok(ov);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/verifier-ov-masse")
    public ResponseEntity<Map<String, Boolean>> verifierOVMasse(@RequestBody List<Long> idsDossiers) {
        boolean peutGenerer = ordreVirementUnlService.peutGenererOVMasse(idsDossiers);
        Map<String, Boolean> response = new HashMap<>();
        response.put("peutGenerer", peutGenerer);
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/anciens/{prestation}/{annee}")
    public ResponseEntity<List<OrdreVirementUnl>> getAnciensOrdres(
            @PathVariable String prestation,
            @PathVariable String annee) {
        return ResponseEntity.ok(ordreVirementUnlService.getAnciensOrdres(prestation, annee));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrdreVirementUnl(@PathVariable UUID id) {
        ordreVirementUnlService.deleteOrdreVirementUnlById(id);
        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/{id}/enregistrer-fichiers")
    public ResponseEntity<?> enregistrerFichiers(
            @PathVariable UUID id,
            @RequestBody Map<String, String> fichiers) {
        try {
            String cheminOV = fichiers.get("cheminOV");
            String cheminUNL = fichiers.get("cheminUNL");

            OrdreVirementUnl ov = ordreVirementUnlService.enregistrerCheminsFichiers(id, cheminOV, cheminUNL);
            return ResponseEntity.ok(ov);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Erreur lors de l'enregistrement: " + e.getMessage()));
        }
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/{id}/fichiers")
    public ResponseEntity<?> getFichiers(@PathVariable UUID id) {
        try {
            Map<String, String> contenus = ordreVirementUnlService.getContenuFichiers(id);
            return ResponseEntity.ok(contenus);
        } catch (IOException e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Erreur de lecture: " + e.getMessage()));
        }
    }



    // Nouvelle méthode pour vérifier si les fichiers existent
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/{id}/verifier-fichiers")
    public ResponseEntity<?> verifierFichiers(@PathVariable UUID id) {
        Map<String, Boolean> result = ordreVirementUnlService.verifierFichiersExistent(id);
        return ResponseEntity.ok(result);
    }

    @Value("${file.upload-dir}")
    private String uploadDir;
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/fichiers/{filename:.+}")
    public ResponseEntity<Resource> telechargerFichier(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                String contentType = filename.endsWith(".pdf")
                        ? "application/pdf"
                        : "text/plain";

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            }

            return ResponseEntity.notFound().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}