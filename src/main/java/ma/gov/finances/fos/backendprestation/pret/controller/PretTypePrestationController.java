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

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<TypePrestationResponse> update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody SaveTypePrestationRequest request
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
