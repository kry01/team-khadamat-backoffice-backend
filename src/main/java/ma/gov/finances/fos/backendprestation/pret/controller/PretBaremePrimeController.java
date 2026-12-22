package ma.gov.finances.fos.backendprestation.pret.controller;

import ma.gov.finances.fos.backendprestation.pret.service.PretBaremePrimeService;
import ma.gov.finances.fos.backendprestation.pret.service.PretBaremePrimeService.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pret/backoffice/bareme-prime")
public class PretBaremePrimeController {

    private final PretBaremePrimeService service;
    private final PretRoleService roleService;

    public PretBaremePrimeController(PretBaremePrimeService service, PretRoleService roleService) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<BaremePrimeItemDto>> listAll(Authentication auth) {
        roleService.requirePermission(auth, "configuration:read");
        return ResponseEntity.ok(service.listAll());
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping
    public ResponseEntity<List<BaremePrimeItemDto>> bulkSave(
            Authentication auth,
            @RequestBody BulkSaveBaremePrimeRequest request
    ) {
        roleService.requirePermission(auth, "configuration:write");
        return ResponseEntity.ok(service.bulkSave(request));
    }
}
