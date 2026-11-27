package ma.gov.finances.fos.backendprestation.controller;

import jakarta.servlet.http.HttpServletRequest;
import ma.gov.finances.fos.backendprestation.dto.FactureEstivageScanDTO;
import ma.gov.finances.fos.backendprestation.service.FichierService;
import ma.gov.finances.fos.backendprestation.service.ScanDocumentEstivageService;
import ma.gov.finances.fos.backendprestation.util.FileValidationUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import ma.gov.finances.fos.backendprestation.service.DossierEstivageEteService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dossiers-estivage-ete")
public class DossierEstivageEteController {
    private final DossierEstivageEteService dossierService;
    private final ScanDocumentEstivageService scanDocumentEstivageService;
    //private final ScanDocumentStorage storage;

    @Value("${fichier.upload.directory}")
    private String uploadDir;

    private final FichierService fichierService;

    public DossierEstivageEteController(DossierEstivageEteService dossierService, ScanDocumentEstivageService scanDocumentEstivageService, FichierService fichierService) {
        this.dossierService = dossierService;
        this.scanDocumentEstivageService = scanDocumentEstivageService;
        //this.storage = storage;
        this.fichierService = fichierService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<DossierEstivageEte>> getAllDossierEstivageEtes(
            @RequestParam(required = false) Integer annee) {
        return ResponseEntity.ok(dossierService.getAllDossierEstivageEtes(annee));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<DossierEstivageEte> getDossierEstivageEteById(@PathVariable Long id) throws ElementNotFoundException {
        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(id);
        return ResponseEntity.status(HttpStatus.OK).body(dossier);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/adherent/{matricule}")
    public ResponseEntity<List<DossierEstivageEte>> getDossierEstivageEtesByAdherent(@PathVariable Integer matricule) {
        List<DossierEstivageEte> dossiers = dossierService.getDossierEstivageEtesByAdherent(matricule);
        return ResponseEntity.status(HttpStatus.OK).body(dossiers);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/adherent/{matricule}/stats")
    public ResponseEntity<?> getBeneficeStats(@PathVariable Integer matricule) {
        try {
            Map<String, Object> stats = dossierService.calculerStatsBenefices(matricule);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors du calcul des statistiques",
                    "message", e.getMessage()
            ));
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping
    public ResponseEntity<DossierEstivageEte> saveDossierEstivageEte(@RequestBody DossierEstivageEte dossier) throws ElementNotFoundException, CantProceedException {
        DossierEstivageEte dossier1 = dossierService.saveDossierEstivageEte(dossier);
        return ResponseEntity.status(HttpStatus.CREATED).body(dossier1);
    }



    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PutMapping("/{id}/rejeter")
    public ResponseEntity<DossierEstivageEte> rejeterDossierEstivage(@PathVariable Long id, @RequestBody String motif,
                                                                     @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();
        DossierEstivageEte dossierEstivageEte = dossierService.refuserDossierById(id, motif, auteur);
        return ResponseEntity.ok(dossierEstivageEte);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PutMapping("/{id}/viser")
    public ResponseEntity<DossierEstivageEte> viserDossierEstivage(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();

        DossierEstivageEte dossier =
                dossierService.viserDossier(id, auteur);

        return ResponseEntity.ok(dossier);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PutMapping("/{id}/rejet-adherent")
    public ResponseEntity<DossierEstivageEte> rejeterAdherentDossierEstivage(@PathVariable Long id, @RequestBody String motif) throws ElementNotFoundException, CantProceedException {
        DossierEstivageEte dossierEstivageEte = dossierService.annulerDossierPourAdherentById(id, motif);
        return ResponseEntity.ok(dossierEstivageEte);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PutMapping("/{id}/rejet-sans-benefice")
    public ResponseEntity<?> rejetersansBenefice(
            @PathVariable Long id,
            @RequestParam("motif") String motif,
            @RequestParam("fichier") MultipartFile fichier,
            @AuthenticationPrincipal Jwt jwt
    ) {

        String auteur = jwt.getSubject();
        dossierService.rejeterSansBenefice(id, motif, fichier, auteur);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PutMapping("/{id}/rejet-avec-benefice")
    public ResponseEntity<?> rejeterAvecBenefice(
            @PathVariable Long id,
            @RequestParam("motif") String motif,
            @RequestParam("fichier") MultipartFile fichier,
            @AuthenticationPrincipal Jwt jwt
    ) {

        String auteur = jwt.getSubject();
        dossierService.rejeterAvecBenefice(id, motif, fichier, auteur);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @GetMapping("/{id}/justificatif-rejet")
    public ResponseEntity<Resource> getJustificatifRejet(@PathVariable Long id) throws IOException, ElementNotFoundException {
        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(id);

        if (dossier.getCheminJustificatifRejet() == null) {
            return ResponseEntity.notFound().build();
        }
        String uploadDirRejet = uploadDir + "justificatifs-rejet/";

        Path base = Paths.get(uploadDirRejet).toAbsolutePath().normalize();
        Path fichierPath = base.resolve(dossier.getCheminJustificatifRejet()).normalize();

        if (!fichierPath.startsWith(base)) {
            return ResponseEntity.badRequest().build();
        }

        if (!Files.exists(fichierPath) || !Files.isReadable(fichierPath)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(fichierPath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        Resource resource = new UrlResource(fichierPath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fichierPath.getFileName().toString() + "\"")
                .body(resource);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping(value = "/{id}/justif-paiement")
    public ResponseEntity<?> uploadJustifPaiement(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {

        dossierService.uploadJustifPaiement(id, file);

        return ResponseEntity.ok().build();

    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/justif-paiement")
    public ResponseEntity<Resource> getJustifPaiement(@PathVariable Long id) throws ElementNotFoundException, IOException {
        String uploadDirjustif = uploadDir + "justificatifs-paiement";
        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(id);
        if (dossier.getJustifPaiement() == null) {
            return ResponseEntity.notFound().build();
        }
        Path base = Paths.get(uploadDirjustif).toAbsolutePath().normalize();
        Path fichierPath = base.resolve(dossier.getJustifPaiement()).normalize();

        if (!fichierPath.startsWith(base)) {
            return ResponseEntity.badRequest().build();
        }

        if (!Files.exists(fichierPath) || !Files.isReadable(fichierPath)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(fichierPath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        Resource resource = new UrlResource(fichierPath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fichierPath.getFileName().toString() + "\"")
                .body(resource);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping(value = "/{id}/extourner-virement", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DossierEstivageEte> extournerDossierEstivage(
            @PathVariable Long id,
            @RequestParam("motif") String motif,
            @RequestParam("justificatif") MultipartFile justificatif,
            @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException, IOException {

        String auteur = jwt.getSubject();
        DossierEstivageEte dossier = dossierService.extournerDossierEstivageEte(id, motif, justificatif, auteur);
        return ResponseEntity.ok(dossier);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/justif-extourne")
    public ResponseEntity<Resource> getJustifExtourne(@PathVariable Long id) throws ElementNotFoundException, IOException {
        String uploadDirjustif = uploadDir + "extourne/";
        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(id);
        if (dossier.getExtourneJustif() == null) {
            return ResponseEntity.notFound().build();
        }
        Path base = Paths.get(uploadDirjustif).toAbsolutePath().normalize();
        Path fichierPath = base.resolve(dossier.getExtourneJustif()).normalize();

        if (!fichierPath.startsWith(base)) {
            return ResponseEntity.badRequest().build();
        }

        if (!Files.exists(fichierPath) || !Files.isReadable(fichierPath)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(fichierPath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        Resource resource = new UrlResource(fichierPath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + fichierPath.getFileName().toString() + "\"")
                .body(resource);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping(value = "/{dossierId}/scan-documents", consumes = "multipart/form-data")
    public ResponseEntity<?> soumettreScanDocuments(
            @PathVariable Long dossierId,
            @RequestParam("factures") String facturesJson,
            @RequestParam("file") MultipartFile file, HttpServletRequest request) {


        try {
            DossierEstivageEte dossier = scanDocumentEstivageService.soumettreScanDocuments(dossierId, facturesJson, file);
            return ResponseEntity.ok(Map.of(
                    "message", "Documents envoyés avec succès.",
                    "statut", dossier.getDernierStatut()
            ));
        } catch (FileValidationUtil.ValidationException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Une erreur inattendue est survenue lors de l'envoi des documents."));
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/factures-scan-list")
    public ResponseEntity<List<FactureEstivageScanDTO>> listFacturesScannees(@PathVariable Long id, HttpServletRequest request) {
        List<FactureEstivageScanDTO> list = scanDocumentEstivageService.getFactureScanByDossier(id);
        return ResponseEntity.ok(list);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{dossierId}/scan-document")
    public ResponseEntity<Resource> telecharger(@PathVariable Long dossierId)
            throws IOException, ElementNotFoundException {

//        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(dossierId);
//        String nomFichier = dossier.getScanFacturesDocument();

        DossierEstivageEte dossier = dossierService.getDossierEstivageEteById(dossierId);
        return fichierService.inline("scan-documents", dossier.getScanFacturesDocument());
//        MediaType contentType = MediaTypeFactory.getMediaType(nomFichier)
//                .orElse(MediaType.APPLICATION_OCTET_STREAM);
//
//        return ResponseEntity.ok()
//                .contentType(contentType)
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        ContentDisposition.inline()
//                                .filename(Paths.get(nomFichier).getFileName().toString())
//                                .build().toString())
//                .body(resource);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/{id}/rejeter-pour-rescan")
    public ResponseEntity<DossierEstivageEte> RejetPourRescanDossierEstivage(@PathVariable Long id, @RequestBody String motif,
                                                                             @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();
        DossierEstivageEte dossierEstivageEte = scanDocumentEstivageService.rejeterPourRescan(id, motif, auteur);
        return ResponseEntity.ok(dossierEstivageEte);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/{id}/rejet-definitif")
    public ResponseEntity<DossierEstivageEte> RejetDefinitifDossierEstivage(@PathVariable Long id, @RequestBody String motif,
                                                                            @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();
        DossierEstivageEte dossierEstivageEte = scanDocumentEstivageService.rejetDefinitif(id, motif, auteur);
        return ResponseEntity.ok(dossierEstivageEte);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/{id}/valider-facturation")
    public ResponseEntity<DossierEstivageEte> validerFacturationDossier(@PathVariable Long id,
                                                                        @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();
        DossierEstivageEte dossierEstivageEte = scanDocumentEstivageService.validerFacturationDossier(id, auteur);
        return ResponseEntity.ok(dossierEstivageEte);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/{id}/modifier-factures-scan")
    public ResponseEntity<?> modifierFacturesScan(
            @PathVariable Long id,
            @RequestBody List<FactureEstivageScanDTO> factures,
            @AuthenticationPrincipal Jwt jwt
    ) throws ElementNotFoundException {

        String auteur = jwt.getSubject();

        try {
            List<FactureEstivageScanDTO> updated = scanDocumentEstivageService.modifierFacturesScan(id, factures, auteur);
            return ResponseEntity.ok(updated);
        } catch (ElementNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }


}