package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretDemandeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretDemandeBackofficeService;
import ma.gov.finances.fos.backendprestation.pret.service.PretDemandeBackofficeService.BoFileDownload;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pret/backoffice/demandes")
public class PretDemandeBackofficeController {

    private final PretDemandeBackofficeService service;
    private final PretRoleService roleService;

    public PretDemandeBackofficeController(
            PretDemandeBackofficeService service,
            PretRoleService roleService
    ) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/filters")
    public ResponseEntity<BoDemandeFilterMetadata> filters(Authentication auth) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.getFilterMetadata(auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<BoDemandeListItem>> list(
            Authentication auth,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long prestationId,
            @RequestParam(required = false) Integer year
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.listDemandes(q, status, prestationId, year, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/export")
    public ResponseEntity<List<Map<String, Object>>> export(
            Authentication auth,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long prestationId,
            @RequestParam(required = false) Integer year
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.exportDemandes(q, status, prestationId, year, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/batch-send-daf")
    public ResponseEntity<BatchSendToDafResponse> batchSendToDaf(
            Authentication auth,
            @RequestBody BatchSendToDafRequest body
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.batchSendToDaf(body, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/batch-transition")
    public ResponseEntity<BatchTransitionResponse> batchTransition(
            Authentication auth,
            @Valid @RequestBody BatchTransitionRequest body
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.batchTransition(body, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<BoDemandeDetail> getById(
            Authentication auth,
            @PathVariable Long id
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.getDemandeDetail(id, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/transition")
    public ResponseEntity<BoDemandeDetail> executeTransition(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody ExecuteTransitionRequest body
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.executeTransition(id, body, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}/notary")
    public ResponseEntity<BoDemandeDetail> updateNotaryInfo(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody UpdateNotaryRequest body
    ) {
        roleService.requirePermission(auth, "requests:read");
        return ResponseEntity.ok(service.updateNotaryInfo(id, body, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/files/{fileId}")
    public ResponseEntity<Resource> downloadFile(
            Authentication auth,
            @PathVariable Long fileId
    ) {
        roleService.requirePermission(auth, "requests:read");
        BoFileDownload dl = service.downloadFile(fileId, auth);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(dl.contentType());
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + dl.originalName() + "\"")
                .body(dl.resource());
    }
}
