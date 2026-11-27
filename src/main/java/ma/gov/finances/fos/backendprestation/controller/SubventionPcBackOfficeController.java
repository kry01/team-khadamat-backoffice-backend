package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.dto.ActionSubventionPcRequest;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.model.HistoriqueDemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.service.FichierService;
import ma.gov.finances.fos.backendprestation.service.SubventionPcBackOfficeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Back-office de la prestation "Subvention achat PC/Tablette" (annexe 2).
 */
@RestController
@RequestMapping("/api/subvention-pc")
public class SubventionPcBackOfficeController {
    @Value("${fichier.upload.directory}")
    private String uploadDir;
    private final SubventionPcBackOfficeService service;

    private final FichierService fichierService;

    public SubventionPcBackOfficeController(SubventionPcBackOfficeService service, FichierService fichierService) {
        this.service = service;
        this.fichierService = fichierService;
    }

    /* ------------------------------------------------------------------ */
    /* Consultation                                                        */
    /* ------------------------------------------------------------------ */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/demandes")
    public ResponseEntity<List<DemandeSubventionPc>> rechercher(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Integer matricule,
            @RequestParam(required = false) String recherche) {

        return ResponseEntity.ok(
                service.rechercher(annee, statut, matricule, recherche)
        );
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/demandes/{id}")
    public ResponseEntity<DemandeSubventionPc> detail(@PathVariable Long id)
            throws ElementNotFoundException {

        return ResponseEntity.ok(service.getDemandeById(id));
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/demandes/{id}/historique")
    public ResponseEntity<List<HistoriqueDemandeSubventionPc>> historique(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getHistorique(id));
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Long>> statistiques(
            @RequestParam(required = false) Integer annee) {

        return ResponseEntity.ok(service.compterParStatut(annee));
    }

    /* ------------------------------------------------------------------ */
    /* Documents scannés                                                  */
    /* ------------------------------------------------------------------ */

    /**
     * Récupération d'une pièce scannée.
     * <p>
     * type autorisé :
     * - facture
     * - attestation
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/demandes/{id}/document/{type}")
    public ResponseEntity<Resource> document(
            @PathVariable Long id,
            @PathVariable String type)
            throws ElementNotFoundException, MalformedURLException {

        DemandeSubventionPc demande = service.getDemandeById(id);

        /*
         * On détermine explicitement le fichier demandé.
         * Tout autre type est refusé.
         */
        String nomFichier;

        if ("facture".equalsIgnoreCase(type)) {

            nomFichier = demande.getScanFacture();

        } else if ("attestation".equalsIgnoreCase(type)) {

            nomFichier = demande.getScanAttestationScolarite();

        } else {

            return ResponseEntity.badRequest().build();
        }

        /*
         * Aucun fichier enregistré dans la demande.
         */
        if (nomFichier == null || nomFichier.isBlank()) {
            return ResponseEntity.notFound().build();
        }

        return fichierService.inline("subvention-pc/" + demande.getMatricule(), nomFichier);
    }

    /* ------------------------------------------------------------------ */
    /* Fiche incident / justificatif de paiement                           */
    /* ------------------------------------------------------------------ */

    /**
     * Dépôt de la fiche incident (ou du justificatif de paiement).
     * Fichier PDF, JPG ou PNG, 5 Mo maximum (contrôlé dans le service).
     */
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping(value = "/demandes/{id}/justif-paiement", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadJustifPaiement(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
            ,
            @AuthenticationPrincipal Jwt jwt) {

        String utilisateur = jwt.getSubject();

        service.uploadJustifPaiement(id, file, utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Fiche incident enregistree.")
        );
    }

    /**
     * Consultation de la fiche incident, affichée dans le navigateur.
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/demandes/{id}/justif-paiement")
    public ResponseEntity<Resource> getJustifPaiement(@PathVariable Long id)
            throws ElementNotFoundException, IOException {

        DemandeSubventionPc demande = service.getDemandeById(id);

        if (demande.getJustifPaiement() == null || demande.getJustifPaiement().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Path base = Paths.get(uploadDir + "justificatifs-paiement-spc").toAbsolutePath().normalize();
        Path fichierPath = base.resolve(demande.getJustifPaiement()).normalize();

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

    @PutMapping("/demandes/{id}/accepter")
    public ResponseEntity<?> accepter(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.accepter(List.of(id), utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande acceptee.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PutMapping("/demandes/{id}/valider")
    public ResponseEntity<?> valider(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.valider(List.of(id), utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande validee.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PutMapping("/demandes/{id}/rejeter")
    public ResponseEntity<?> rejeter(
            @PathVariable Long id,
            @RequestBody String motif,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.rejeter(List.of(id), motif, utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande rejetee.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PutMapping("/demandes/{id}/rejeter-pour-rescan")
    public ResponseEntity<?> rejeterPourRescan(
            @PathVariable Long id,
            @RequestBody String motif,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.rejeterPourRescan(List.of(id), motif, utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande renvoyee pour nouveau scan.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PutMapping("/demandes/{id}/envoyer-daf")
    public ResponseEntity<?> envoyerDaf(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.envoyerDaf(List.of(id), utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande envoyee a la DAF.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @PutMapping("/demandes/{id}/retour-daf")
    public ResponseEntity<?> retourDaf(
            @PathVariable Long id,
            @RequestBody String motif,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.retourDaf(List.of(id), motif, utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande retournee au metier.")
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS','DAF')")
    @PutMapping("/demandes/{id}/viser")
    public ResponseEntity<?> viser(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        service.viser(List.of(id), utilisateur);

        return ResponseEntity.ok(
                Map.of("message", "Demande visee.")
        );
    }

    /* ------------------------------------------------------------------ */
    /* Actions groupees                                                    */
    /* ------------------------------------------------------------------ */
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/demandes/actions/accepter")
    public ResponseEntity<?> accepterGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.accepter(
                requete.getIds(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PostMapping("/demandes/actions/valider")
    public ResponseEntity<?> validerGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.valider(
                requete.getIds(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PostMapping("/demandes/actions/rejeter")
    public ResponseEntity<?> rejeterGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.rejeter(
                requete.getIds(),
                requete.getMotif(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PostMapping("/demandes/actions/rejeter-pour-rescan")
    public ResponseEntity<?> rescanGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.rejeterPourRescan(
                requete.getIds(),
                requete.getMotif(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")

    @PostMapping("/demandes/actions/envoyer-daf")
    public ResponseEntity<?> envoyerDafGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.envoyerDaf(
                requete.getIds(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @PostMapping("/demandes/actions/retour-daf")
    public ResponseEntity<?> retourDafGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.retourDaf(
                requete.getIds(),
                requete.getMotif(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DPS','DAF')")

    @PostMapping("/demandes/actions/viser")
    public ResponseEntity<?> viserGroupe(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.viser(
                requete.getIds(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DAF')")

    @PostMapping("/demandes/actions/generer-ov")
    public ResponseEntity<?> genererOv(
            @RequestBody ActionSubventionPcRequest requete,
            @AuthenticationPrincipal Jwt jwt)
            throws CantProceedException {
        String utilisateur = jwt.getSubject();

        int n = service.genererOv(
                requete.getIds(),
                requete.getRefOv(),
                utilisateur
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }
}