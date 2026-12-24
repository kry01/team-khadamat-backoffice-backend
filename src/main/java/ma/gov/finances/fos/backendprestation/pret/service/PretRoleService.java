package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.model.Profil;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretPermission;
import ma.gov.finances.fos.backendprestation.pret.model.PretRole;
import ma.gov.finances.fos.backendprestation.pret.model.PretRolePermission;
import ma.gov.finances.fos.backendprestation.pret.model.PretUserRole;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPermissionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretReferentielRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretRolePermissionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretRoleRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretUserRoleRepository;
import ma.gov.finances.fos.backendprestation.repository.GestionnaireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PretRoleService {

    private final PretRoleRepository roleRepository;
    private final PretPermissionRepository permissionRepository;
    private final PretRolePermissionRepository rolePermissionRepository;
    private final PretUserRoleRepository userRoleRepository;
    private final GestionnaireRepository gestionnaireRepository;
    private final PretReferentielRepository referentielRepository;

    public PretRoleService(
            PretRoleRepository roleRepository,
            PretPermissionRepository permissionRepository,
            PretRolePermissionRepository rolePermissionRepository,
            PretUserRoleRepository userRoleRepository,
            GestionnaireRepository gestionnaireRepository,
            PretReferentielRepository referentielRepository
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.userRoleRepository = userRoleRepository;
        this.gestionnaireRepository = gestionnaireRepository;
        this.referentielRepository = referentielRepository;
    }

    @Transactional
    public void seedDefaultRbac() {
        List<String> allRequestBlockCodes = List.of(
                "request:view:financial",
                "request:view:member",
                "request:view:notary",
                "request:view:custom_fields",
                "request:view:documents",
                "request:view:amortization",
                "request:view:eligibility",
                "request:view:history"
        );
        boolean newlySeededBlockPerms = permissionRepository.findByCode("request:view:financial").isEmpty();

        List<Object[]> defaultPermissions = List.of(
                new Object[]{"dashboard:read", "Consulter la vue d’ensemble", "Espace de travail", 1},
                new Object[]{"requests:read", "Consulter les demandes de prêt & don", "Traitement métier", 2},
                new Object[]{"requests:review", "Instruire et contrôler les pièces justificatives", "Traitement métier", 3},
                new Object[]{"requests:rescan", "Demander un nouveau scan des pièces", "Traitement métier", 4},
                new Object[]{"business:approve", "Valider ou rejeter un dossier métier", "Traitement métier", 5},
                new Object[]{"business:send_daf", "Transmettre les dossiers validés à la DAF (Niveau 2)", "Traitement métier", 6},
                new Object[]{"finance:read", "Consulter les dossiers financiers (DAF)", "Finance & DAF", 7},
                new Object[]{"finance:approve", "Accorder le visa financier DAF", "Finance & DAF", 7},
                new Object[]{"cmr:write", "Traiter les confirmations CMR (retraités)", "Finance & DAF", 8},
                new Object[]{"transfers:write", "Générer les ordres de virement (OV)", "Finance & DAF", 9},
                new Object[]{"configuration:read", "Consulter les types et prestations paramétrables", "Paramétrage", 10},
                new Object[]{"configuration:write", "Créer et modifier les types, prestations et paramètres", "Paramétrage", 11},
                new Object[]{"members:read", "Consulter le référentiel des adhérents", "Adhérents", 12},
                new Object[]{"members:write", "Créer et modifier les fiches adhérents", "Adhérents", 13},
                new Object[]{"users:read", "Consulter les comptes utilisateurs", "Administration", 14},
                new Object[]{"users:write", "Créer, modifier et activer/désactiver les utilisateurs", "Administration", 15},
                new Object[]{"users:roles:write", "Attribuer des rôles aux utilisateurs", "Administration", 16},
                new Object[]{"roles:read", "Consulter les rôles et habilitations", "Administration", 17},
                new Object[]{"roles:write", "Créer et modifier les rôles et leurs permissions", "Administration", 18},
                new Object[]{"request:view:financial", "Synthèse financière", "Blocs visibles — Demande", 19},
                new Object[]{"request:view:member", "Adhérent & Coordonnées", "Blocs visibles — Demande", 20},
                new Object[]{"request:view:notary", "Coordonnées & RIB du notaire", "Blocs visibles — Demande", 21},
                new Object[]{"request:view:custom_fields", "Informations saisies par l’adhérent", "Blocs visibles — Demande", 22},
                new Object[]{"request:view:documents", "Pièces justificatives", "Blocs visibles — Demande", 23},
                new Object[]{"request:view:amortization", "Contrat & Tableau d’amortissement", "Blocs visibles — Demande", 24},
                new Object[]{"request:view:eligibility", "Contrôles d’éligibilité", "Blocs visibles — Demande", 25},
                new Object[]{"request:view:history", "Historique du workflow", "Blocs visibles — Demande", 26}
        );

        Map<String, PretPermission> permMap = new LinkedHashMap<>();
        for (Object[] row : defaultPermissions) {
            String code = (String) row[0];
            PretPermission perm = permissionRepository.findByCode(code).orElseGet(() -> {
                PretPermission p = new PretPermission();
                p.setCode(code);
                return p;
            });
            perm.setLabel((String) row[1]);
            perm.setGroupName((String) row[2]);
            perm.setDisplayOrder((Integer) row[3]);
            permMap.put(code, permissionRepository.save(perm));
        }

        // Ensure ADMIN role exists and ALWAYS owns ALL permissions
        PretRole adminRole = ensureRole(
                "ADMIN",
                "Administrateur",
                "Accès complet à l’ensemble du module Prêts & Dons, au paramétrage et à l’administration.",
                true,
                true
        );
        syncRolePermissionsExact(adminRole.getId(), permMap.values().stream().map(PretPermission::getId).toList());

        // Seed other default roles only if not yet present
        if (roleRepository.findByCodeIgnoreCase("METIER").isEmpty()) {
            PretRole metier = ensureRole(
                    "METIER",
                    "Gestionnaire Métier",
                    "Instruction des dossiers, contrôle des pièces, demandes de rescan et gestion des adhérents.",
                    true,
                    false
            );
            grantByCodes(metier.getId(), permMap, List.of(
                    "dashboard:read", "requests:read", "requests:review", "requests:rescan",
                    "business:approve", "members:read", "members:write",
                    "request:view:financial", "request:view:member", "request:view:notary",
                    "request:view:custom_fields", "request:view:documents",
                    "request:view:amortization", "request:view:eligibility", "request:view:history"
            ));
        }

        if (roleRepository.findByCodeIgnoreCase("DAF").isEmpty()) {
            PretRole daf = ensureRole(
                    "DAF",
                    "Validateur DAF",
                    "Contrôle financier, visa DAF, confirmations CMR et génération des ordres de virement.",
                    true,
                    false
            );
            grantByCodes(daf.getId(), permMap, List.of(
                    "dashboard:read", "requests:read", "finance:read", "finance:approve",
                    "cmr:write", "transfers:write",
                    "request:view:financial", "request:view:member", "request:view:notary",
                    "request:view:custom_fields", "request:view:documents",
                    "request:view:amortization", "request:view:eligibility", "request:view:history"
            ));
        }

        if (roleRepository.findByCodeIgnoreCase("CONSULTATION").isEmpty()) {
            PretRole consult = ensureRole(
                    "CONSULTATION",
                    "Consultation",
                    "Consultation en lecture seule du tableau de bord et des dossiers.",
                    true,
                    false
            );
            grantByCodes(consult.getId(), permMap, List.of(
                    "dashboard:read", "requests:read",
                    "request:view:financial", "request:view:member", "request:view:notary",
                    "request:view:custom_fields", "request:view:documents",
                    "request:view:amortization", "request:view:eligibility", "request:view:history"
            ));
        }

        // One-time non-breaking backfill: existing non-admin roles with requests:read start with all 8 blocks visible
        if (newlySeededBlockPerms) {
            PretPermission requestsReadPerm = permMap.get("requests:read");
            if (requestsReadPerm != null) {
                for (PretRole existingRole : roleRepository.findAllByOrderByIdAsc()) {
                    if (existingRole.isPermissionsLocked()) continue;
                    boolean hasRequestsRead = rolePermissionRepository.findByRoleId(existingRole.getId()).stream()
                            .anyMatch(rp -> requestsReadPerm.getId().equals(rp.getPermissionId()));
                    if (hasRequestsRead) {
                        grantByCodes(existingRole.getId(), permMap, allRequestBlockCodes);
                    }
                }
            }
        }

        // Ensure every existing Gestionnaire without assigned roles gets their default role
        for (Gestionnaire g : gestionnaireRepository.findAll()) {
            if (userRoleRepository.findByGestionnaireId(g.getId()).isEmpty()) {
                String defaultCode = defaultRoleCodeForProfil(g.getProfil());
                roleRepository.findByCodeIgnoreCase(defaultCode).ifPresent(role -> {
                    PretUserRole ur = new PretUserRole();
                    ur.setGestionnaireId(g.getId());
                    ur.setRoleId(role.getId());
                    userRoleRepository.save(ur);
                });
            }
        }
    }

    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .map(p -> new PermissionResponse(p.getId(), p.getCode(), p.getLabel(), p.getGroupName(), p.getDisplayOrder()))
                .toList();
    }

    public List<RoleResponse> listRoles() {
        Map<Long, String> permCodeById = permissionRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .collect(Collectors.toMap(PretPermission::getId, PretPermission::getCode));
        List<PretRole> all = roleRepository.findAllByOrderByIdAsc();
        Map<Long, String> roleNameById = all.stream()
                .collect(Collectors.toMap(PretRole::getId, PretRole::getName, (a, b) -> a));
        Map<String, String> structureLabels = loadStructureLabels();

        return all.stream()
                .map(role -> toRoleResponse(role, permCodeById, roleNameById, structureLabels))
                .toList();
    }

    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {
        String normalizedCode = request.code().trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        if (normalizedCode.length() < 2) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_ROLE_CODE", "Le code du rôle doit contenir au moins 2 caractères.");
        }
        if (roleRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_ROLE_CODE", "Un rôle avec le code '" + normalizedCode + "' existe déjà.");
        }

        PretRole parentRole = null;
        if (request.parentRoleId() != null) {
            parentRole = roleRepository.findById(request.parentRoleId())
                    .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "PARENT_ROLE_NOT_FOUND",
                            "Le rôle parent sélectionné est introuvable."));
            if (parentRole.getParentRoleId() != null) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "NESTED_SUBROLE_FORBIDDEN",
                        "Un sous-rôle doit être créé directement sous un rôle principal.");
            }
        }

        PretRole role = new PretRole();
        role.setCode(normalizedCode);
        role.setName(request.name().trim());
        role.setDescription(blankToNull(request.description()));
        role.setParentRoleId(parentRole != null ? parentRole.getId() : null);
        role.setStructureCode(normalizeStructureCode(request.structureCode()));
        role.setSystemRole(false);
        role.setPermissionsLocked(false);
        role.setActive(true);
        role.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretRole saved = roleRepository.save(role);

        if (request.permissions() != null && !request.permissions().isEmpty()) {
            replaceRolePermissionsByCodes(saved.getId(), request.permissions());
        } else if (parentRole != null) {
            List<Long> parentPermIds = rolePermissionRepository.findByRoleId(parentRole.getId()).stream()
                    .map(PretRolePermission::getPermissionId)
                    .distinct()
                    .toList();
            syncRolePermissionsExact(saved.getId(), parentPermIds);
        }

        return getRoleById(saved.getId());
    }

    @Transactional
    public RoleResponse updateRole(Long id, UpdateRoleRequest request) {
        PretRole role = roleRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND", "Rôle introuvable."));

        role.setName(request.name().trim());
        role.setDescription(blankToNull(request.description()));
        if (!role.isPermissionsLocked()) {
            role.setStructureCode(normalizeStructureCode(request.structureCode()));
        }
        roleRepository.save(role);
        return getRoleById(id);
    }

    @Transactional
    public RoleResponse saveRolePermissions(Long id, List<String> permissionCodes) {
        PretRole role = roleRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND", "Rôle introuvable."));

        if (role.isPermissionsLocked()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "ROLE_LOCKED", "Les permissions du rôle Administrateur sont protégées et incluent toutes les autorisations.");
        }

        replaceRolePermissionsByCodes(role.getId(), permissionCodes == null ? List.of() : permissionCodes);
        return getRoleById(id);
    }

    @Transactional
    public void deleteRole(Long id) {
        PretRole role = roleRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND", "Rôle introuvable."));

        if (role.isSystemRole()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "SYSTEM_ROLE", "Un rôle système ne peut pas être supprimé.");
        }
        if (roleRepository.existsByParentRoleId(id)) {
            throw new PretApiException(HttpStatus.CONFLICT, "ROLE_HAS_SUBROLES",
                    "Ce rôle contient encore des sous-rôles. Supprimez d’abord ses sous-rôles.");
        }
        if (userRoleRepository.existsByRoleId(id)) {
            throw new PretApiException(HttpStatus.CONFLICT, "ROLE_IN_USE", "Ce rôle est attribué à un ou plusieurs utilisateurs. Retirez-le d’abord des comptes concernés.");
        }

        rolePermissionRepository.deleteByRoleId(id);
        rolePermissionRepository.flush();
        roleRepository.delete(role);
    }

    public MyAccessResponse getAccessForUsername(String username) {
        Gestionnaire g = gestionnaireRepository.findByUsername(username)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Compte utilisateur introuvable."));

        List<PretUserRole> links = userRoleRepository.findByGestionnaireId(g.getId());
        List<PretRole> roles = new ArrayList<>();
        if (!links.isEmpty()) {
            List<Long> roleIds = links.stream().map(PretUserRole::getRoleId).toList();
            roles.addAll(roleRepository.findAllById(roleIds));
        } else {
            roleRepository.findByCodeIgnoreCase(defaultRoleCodeForProfil(g.getProfil())).ifPresent(roles::add);
        }

        boolean isSuperAdmin = (!links.isEmpty()
                && roles.stream().anyMatch(r -> r.isPermissionsLocked() || "ADMIN".equalsIgnoreCase(r.getCode())))
                || (links.isEmpty() && g.getProfil() == Profil.ADMIN);

        Set<String> perms = new LinkedHashSet<>();
        if (isSuperAdmin) {
            permissionRepository.findAllByOrderByDisplayOrderAscIdAsc()
                    .forEach(p -> perms.add(p.getCode()));
        } else if (!roles.isEmpty()) {
            Map<Long, String> permCodeById = permissionRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                    .collect(Collectors.toMap(PretPermission::getId, PretPermission::getCode));
            List<Long> rIds = roles.stream().map(PretRole::getId).toList();
            for (PretRolePermission rp : rolePermissionRepository.findByRoleIdIn(rIds)) {
                String code = permCodeById.get(rp.getPermissionId());
                if (code != null) perms.add(code);
            }
        }

        String fullName = ((g.getPrenom() != null ? g.getPrenom() : "") + " " + (g.getNom() != null ? g.getNom() : "")).trim();
        Map<String, String> structureLabels = loadStructureLabels();

        // Collect all structures granted via the user profile AND via any assigned role / sub-role
        Set<String> allowedStructSet = new LinkedHashSet<>();
        String userStruct = normalizeStructureCode(g.getStructureCode());
        if (userStruct != null) {
            allowedStructSet.add(userStruct);
        }
        for (PretRole r : roles) {
            String rStruct = normalizeStructureCode(r.getStructureCode());
            if (rStruct != null) {
                allowedStructSet.add(rStruct);
            }
        }

        // Determine if user has global (unrestricted) structure scope
        boolean hasUnscopedTransversalRole = false;
        if (!isSuperAdmin && allowedStructSet.isEmpty()) {
            Map<Long, PretRole> allRolesById = roleRepository.findAllByOrderByIdAsc().stream()
                    .collect(Collectors.toMap(PretRole::getId, r -> r, (a, b) -> a));
            for (PretRole r : roles) {
                String rootCode = r.getCode();
                if (r.getParentRoleId() != null) {
                    PretRole parent = allRolesById.get(r.getParentRoleId());
                    if (parent != null) rootCode = parent.getCode();
                }
                if ("ADMIN".equalsIgnoreCase(rootCode) || "DAF".equalsIgnoreCase(rootCode)) {
                    hasUnscopedTransversalRole = true;
                    break;
                }
            }
            if (!hasUnscopedTransversalRole && g.getProfil() == Profil.DAF) {
                hasUnscopedTransversalRole = true;
            }
        }

        boolean globalScope = isSuperAdmin || (allowedStructSet.isEmpty() && hasUnscopedTransversalRole);
        List<String> allowedStructCodes = new ArrayList<>(allowedStructSet);
        List<String> allowedStructLabels = allowedStructCodes.stream()
                .map(c -> structureLabels.getOrDefault(c, c))
                .toList();

        String primaryStructCode = allowedStructCodes.isEmpty() ? null : allowedStructCodes.get(0);
        String primaryStructLabel = allowedStructLabels.isEmpty() ? null : String.join(", ", allowedStructLabels);

        List<String> roleCodes = roles.stream().map(PretRole::getCode).toList();
        List<String> permList = new ArrayList<>(perms);
        boolean canBatchDaf = computeCanSendToDaf(isSuperAdmin, permList, g.getNiveauIntervention());

        return new MyAccessResponse(
                g.getId(),
                g.getUsername(),
                fullName.isEmpty() ? g.getUsername() : fullName,
                g.getProfil(),
                roleCodes,
                roles.stream().map(PretRole::getName).toList(),
                permList,
                primaryStructCode,
                primaryStructLabel,
                g.getNiveauIntervention(),
                canBatchDaf,
                allowedStructCodes,
                allowedStructLabels,
                globalScope
        );
    }

    public boolean isAdmin(MyAccessResponse access) {
        if (access == null) return false;
        if (access.roleCodes() != null && !access.roleCodes().isEmpty()) {
            return access.roleCodes().stream().anyMatch(c -> "ADMIN".equalsIgnoreCase(c));
        }
        return access.profil() == Profil.ADMIN;
    }

    /**
     * Retourne true si l'utilisateur dispose d'un périmètre global sur toutes les structures
     * (Administrateur principal, Sous-Admin sans structure restrictive, ou profil DAF transversal).
     */
    public boolean isGlobalStructureScope(MyAccessResponse access) {
        if (access == null) return false;
        return access.globalStructureScope() || isAdmin(access);
    }

    /**
     * Vérifie si l'utilisateur est autorisé à accéder à une ressource rattachée à targetStructureCode.
     */
    public boolean canAccessStructure(MyAccessResponse access, String targetStructureCode) {
        if (access == null) return false;
        if (isGlobalStructureScope(access)) return true;
        List<String> allowed = access.allowedStructureCodes() != null ? access.allowedStructureCodes() : List.of();
        String targetStruct = targetStructureCode != null ? targetStructureCode.trim() : "";
        if (!allowed.isEmpty()) {
            return !targetStruct.isEmpty() && allowed.stream().anyMatch(c -> c.equalsIgnoreCase(targetStruct));
        }
        // Utilisateur métier sans structure rattachée : ne peut jamais accéder aux prestations rattachées à une structure
        return targetStruct.isEmpty();
    }

    public void assertCanAccessStructure(MyAccessResponse access, String targetStructureCode, String resourceLabel) {
        if (!canAccessStructure(access, targetStructureCode)) {
            throw new PretApiException(
                    HttpStatus.FORBIDDEN,
                    "FORBIDDEN_STRUCTURE",
                    "Accès refusé : " + resourceLabel + " ne relève pas de votre structure métier."
            );
        }
    }

    public boolean canSendToDaf(MyAccessResponse access) {
        if (access == null) return false;
        return computeCanSendToDaf(isAdmin(access), access.permissions(), access.niveauIntervention());
    }

    private static boolean computeCanSendToDaf(
            boolean isSuperAdmin,
            List<String> permissions,
            Integer niveauIntervention
    ) {
        if (isSuperAdmin) return true;
        List<String> perms = permissions != null ? permissions : List.of();
        if (niveauIntervention != null) {
            if (niveauIntervention < 2) {
                return false;
            }
            return perms.contains("business:send_daf") || perms.contains("business:approve");
        }
        return perms.contains("business:send_daf");
    }

    public void requirePermission(Authentication auth, String permissionCode) {
        if (auth == null || auth.getName() == null) {
            throw new PretApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentification requise.");
        }
        MyAccessResponse access = getAccessForUsername(auth.getName());
        if (!access.permissions().contains(permissionCode)) {
            throw new PretApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Vous n’avez pas l’autorisation nécessaire pour effectuer cette action.");
        }
    }

    @Transactional
    public void assignRolesToUser(Long gestionnaireId, List<Long> roleIds, Profil fallbackProfil) {
        userRoleRepository.deleteByGestionnaireId(gestionnaireId);
        userRoleRepository.flush();
        List<Long> effectiveIds = new ArrayList<>();
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long rid : roleIds) {
                if (rid != null && !effectiveIds.contains(rid) && roleRepository.existsById(rid)) {
                    effectiveIds.add(rid);
                }
            }
        }
        if (effectiveIds.isEmpty() && fallbackProfil != null) {
            roleRepository.findByCodeIgnoreCase(defaultRoleCodeForProfil(fallbackProfil))
                    .ifPresent(r -> effectiveIds.add(r.getId()));
        }
        for (Long rid : effectiveIds) {
            PretUserRole link = new PretUserRole();
            link.setGestionnaireId(gestionnaireId);
            link.setRoleId(rid);
            userRoleRepository.save(link);
        }
    }

    public List<PretRole> getRolesForUser(Long gestionnaireId, Profil fallbackProfil) {
        List<PretUserRole> links = userRoleRepository.findByGestionnaireId(gestionnaireId);
        if (!links.isEmpty()) {
            return roleRepository.findAllById(links.stream().map(PretUserRole::getRoleId).toList());
        }
        if (fallbackProfil != null) {
            return roleRepository.findByCodeIgnoreCase(defaultRoleCodeForProfil(fallbackProfil))
                    .map(List::of)
                    .orElse(List.of());
        }
        return List.of();
    }

    private RoleResponse getRoleById(Long id) {
        PretRole role = roleRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND", "Rôle introuvable."));
        Map<Long, String> permCodeById = permissionRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .collect(Collectors.toMap(PretPermission::getId, PretPermission::getCode));
        Map<Long, String> roleNameById = roleRepository.findAllByOrderByIdAsc().stream()
                .collect(Collectors.toMap(PretRole::getId, PretRole::getName, (a, b) -> a));
        return toRoleResponse(role, permCodeById, roleNameById, loadStructureLabels());
    }

    private RoleResponse toRoleResponse(
            PretRole role,
            Map<Long, String> permCodeById,
            Map<Long, String> roleNameById,
            Map<String, String> structureLabels
    ) {
        List<String> perms = rolePermissionRepository.findByRoleId(role.getId()).stream()
                .map(rp -> permCodeById.get(rp.getPermissionId()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        long usersCount = userRoleRepository.countByRoleId(role.getId());
        String sCode = normalizeStructureCode(role.getStructureCode());
        String sLabel = sCode != null ? structureLabels.getOrDefault(sCode, sCode) : null;
        String parentName = role.getParentRoleId() != null ? roleNameById.get(role.getParentRoleId()) : null;
        return new RoleResponse(
                role.getId(),
                role.getCode(),
                role.getName(),
                role.getDescription(),
                role.isSystemRole(),
                role.isPermissionsLocked(),
                role.isActive(),
                usersCount,
                perms,
                role.getParentRoleId(),
                parentName,
                sCode,
                sLabel
        );
    }

    private Map<String, String> loadStructureLabels() {
        Map<String, String> map = new LinkedHashMap<>();
        for (ma.gov.finances.fos.backendprestation.pret.model.PretReferentiel item :
                referentielRepository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_STRUCTURE_METIER)) {
            if (item.getCode() != null) {
                map.put(item.getCode().trim().toUpperCase(Locale.ROOT), item.getLabel());
            }
        }
        return map;
    }

    private static String normalizeStructureCode(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private void replaceRolePermissionsByCodes(Long roleId, List<String> codes) {
        Map<String, PretPermission> allByCode = permissionRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .collect(Collectors.toMap(PretPermission::getCode, p -> p));
        List<Long> validPermIds = codes.stream()
                .map(allByCode::get)
                .filter(Objects::nonNull)
                .map(PretPermission::getId)
                .distinct()
                .toList();
        syncRolePermissionsExact(roleId, validPermIds);
    }

    private void syncRolePermissionsExact(Long roleId, List<Long> permissionIds) {
        rolePermissionRepository.deleteByRoleId(roleId);
        rolePermissionRepository.flush();
        for (Long pid : permissionIds) {
            PretRolePermission rp = new PretRolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(pid);
            rolePermissionRepository.save(rp);
        }
    }

    private PretRole ensureRole(String code, String name, String desc, boolean systemRole, boolean locked) {
        return roleRepository.findByCodeIgnoreCase(code).orElseGet(() -> {
            PretRole r = new PretRole();
            r.setCode(code);
            r.setName(name);
            r.setDescription(desc);
            r.setSystemRole(systemRole);
            r.setPermissionsLocked(locked);
            r.setActive(true);
            r.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
            return roleRepository.save(r);
        });
    }

    private void grantByCodes(Long roleId, Map<String, PretPermission> permMap, List<String> codes) {
        List<Long> ids = codes.stream()
                .map(permMap::get)
                .filter(Objects::nonNull)
                .map(PretPermission::getId)
                .toList();
        syncRolePermissionsExact(roleId, ids);
    }

    private static String defaultRoleCodeForProfil(Profil profil) {
        if (profil == null) return "CONSULTATION";
        return switch (profil) {
            case ADMIN -> "ADMIN";
            case DPS -> "METIER";
            case DAF -> "DAF";
            case CONSULTATION -> "CONSULTATION";
        };
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
