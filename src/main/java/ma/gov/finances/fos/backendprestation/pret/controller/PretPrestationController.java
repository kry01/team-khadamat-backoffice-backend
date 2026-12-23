package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretPrestationService;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pret/backoffice/prestations")
public class PretPrestationController {

    private final PretPrestationService service;
    private final PretRoleService roleService;

    public PretPrestationController(PretPrestationService service, PretRoleService roleService) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<PrestationResponse>> listAll(Authentication auth) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.listAll(auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<PrestationResponse> getById(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.getById(id, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<PrestationResponse> create(
            Authentication auth,
            @Valid @RequestBody SavePrestationRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<PrestationResponse> update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody SavePrestationRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.update(id, request, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}/toggle-active")
    public ResponseEntity<PrestationResponse> toggleActive(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.toggleActive(id, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        service.delete(id, auth);
        return ResponseEntity.noContent().build();
    }

    // ===== VERSIONS & PARAMÉTRAGE COMPLET =====

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/versions")
    public ResponseEntity<VersionDetailResponse> createVersion(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody CreateVersionRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDraftVersion(id, request, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/versions/{versionId}")
    public ResponseEntity<VersionDetailResponse> getVersionDetail(
            Authentication auth,
            @PathVariable Long versionId
    ) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.getVersionDetail(versionId, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/versions/{versionId}")
    public ResponseEntity<VersionDetailResponse> saveVersionFullConfig(
            Authentication auth,
            @PathVariable Long versionId,
            @Valid @RequestBody SaveVersionFullRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.saveVersionFullConfig(versionId, request, auth));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/versions/{versionId}/status")
    public ResponseEntity<VersionDetailResponse> changeVersionStatus(
            Authentication auth,
            @PathVariable Long versionId,
            @RequestBody Map<String, String> body
    ) {
        roleService.requirePermission(auth, "configuration:write");
        String status = body != null ? body.get("status") : null;
        return ResponseEntity.ok(service.changeVersionStatus(versionId, status, auth));
    }
}
