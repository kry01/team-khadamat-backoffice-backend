package ma.gov.finances.fos.backendprestation.pret.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.service.PretRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pret/backoffice")
public class PretRoleController {

    private final PretRoleService roleService;

    public PretRoleController(PretRoleService roleService) {
        this.roleService = roleService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me/access")
    public ResponseEntity<MyAccessResponse> myAccess(Authentication auth) {
        return ResponseEntity.ok(roleService.getAccessForUsername(auth.getName()));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponse>> listRoles(Authentication auth) {
        roleService.requirePermission(auth, "roles:read");
        return ResponseEntity.ok(roleService.listRoles());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/roles/assignable")
    public ResponseEntity<List<RoleResponse>> listAssignableRoles(Authentication auth) {
        roleService.requirePermission(auth, "users:read");
        return ResponseEntity.ok(roleService.listRoles());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/roles/permissions")
    public ResponseEntity<List<PermissionResponse>> listPermissions(Authentication auth) {
        roleService.requirePermission(auth, "roles:read");
        return ResponseEntity.ok(roleService.listPermissions());
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/roles")
    public ResponseEntity<RoleResponse> createRole(
            Authentication auth,
            @Valid @RequestBody CreateRoleRequest request
    ) {
        roleService.requirePermission(auth, "roles:write");
        return ResponseEntity.status(HttpStatus.CREATED).body(roleService.createRole(request));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/roles/{id}")
    public ResponseEntity<RoleResponse> updateRole(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request
    ) {
        roleService.requirePermission(auth, "roles:write");
        return ResponseEntity.ok(roleService.updateRole(id, request));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/roles/{id}/permissions")
    public ResponseEntity<RoleResponse> savePermissions(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody SaveRolePermissionsRequest request
    ) {
        roleService.requirePermission(auth, "roles:write");
        return ResponseEntity.ok(roleService.saveRolePermissions(id, request.permissions()));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/roles/{id}")
    public ResponseEntity<Void> deleteRole(Authentication auth, @PathVariable Long id) {
        roleService.requirePermission(auth, "roles:write");
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}
