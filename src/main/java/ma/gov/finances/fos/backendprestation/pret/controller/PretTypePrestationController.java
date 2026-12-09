package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import ma.gov.finances.fos.backendprestation.pret.service.PretTypePrestationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pret/backoffice/types")
public class PretTypePrestationController {

    private final PretTypePrestationService service;
    private final PretRoleService roleService;

    public PretTypePrestationController(PretTypePrestationService service, PretRoleService roleService) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<TypePrestationResponse>> listAll(Authentication auth) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.listAll());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<TypePrestationResponse> getById(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.getById(id));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<TypePrestationResponse> create(
            Authentication auth,
            @Valid @RequestBody SaveTypePrestationRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    /** Cas 1 : Sauvegarde directe quand le type n'est lié à aucune prestation. */
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<TypePrestationResponse> updateUnlinked(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody SaveTypePrestationRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.updateUnlinked(id, request));
    }

    /** Cas 2A : Enregistrer le type et appliquer les modifications sur toutes les prestations déjà liées. */
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}/apply-to-linked")
    public ResponseEntity<TypePrestationResponse> updateAndApplyToLinked(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody SaveTypePrestationRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.updateAndApplyToLinked(id, request));
    }

    /** Cas 2B : Dupliquer le type avec les nouvelles modifications sans toucher l'ancien type ni ses prestations liées. */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/duplicate-save")
    public ResponseEntity<TypePrestationResponse> duplicateAndSave(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody DuplicateTypeRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.duplicateAndSave(id, request));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/archive")
    public ResponseEntity<TypePrestationResponse> archive(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.archive(id));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/restore")
    public ResponseEntity<TypePrestationResponse> restore(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.restore(id));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
