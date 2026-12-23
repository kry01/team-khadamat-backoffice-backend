package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretReferentielService;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pret/backoffice/referentiels")
public class PretReferentielController {

    private final PretReferentielService service;
    private final PretRoleService roleService;

    public PretReferentielController(PretReferentielService service, PretRoleService roleService) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ReferentielCatalogResponse> getCatalog(Authentication auth) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.getCatalog());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/structures")
    public ResponseEntity<java.util.List<ReferentielItemResponse>> listStructures() {
        return ResponseEntity.ok(service.listStructuresMetier());
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ReferentielItemResponse> create(
            Authentication auth,
            @Valid @RequestBody SaveReferentielRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<ReferentielItemResponse> update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody UpdateReferentielRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.update(id, request));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "configuration:write");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
