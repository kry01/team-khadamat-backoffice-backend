package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import ma.gov.finances.fos.backendprestation.pret.service.PretUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pret/backoffice/users")
public class PretUserController {

    private final PretUserService service;
    private final PretRoleService roleService;

    public PretUserController(PretUserService service, PretRoleService roleService) {
        this.service = service;
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<PretUserResponse>> list(
            Authentication auth,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "all") String status
    ) {
        roleService.requirePermission(auth, "users:read");
        return ResponseEntity.ok(service.search(q, status));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<PretUserResponse> getById(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "users:read");
        return ResponseEntity.ok(service.getById(id));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<PretUserResponse> create(
            Authentication auth,
            @Valid @RequestBody CreatePretUserRequest request
    ) {
        roleService.requirePermission(auth, "users:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<PretUserResponse> update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody UpdatePretUserRequest request
    ) {
        roleService.requirePermission(auth, "users:write");
        return ResponseEntity.ok(service.update(id, request));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/activate")
    public ResponseEntity<PretUserResponse> activate(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "users:write");
        return ResponseEntity.ok(service.setActif(id, true));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<PretUserResponse> deactivate(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "users:write");
        return ResponseEntity.ok(service.setActif(id, false));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/reset-password")
    public ResponseEntity<PretUserResponse> resetPassword(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody ResetPretUserPasswordRequest request
    ) {
        roleService.requirePermission(auth, "users:write");
        return ResponseEntity.ok(service.resetPassword(id, request));
    }
}
