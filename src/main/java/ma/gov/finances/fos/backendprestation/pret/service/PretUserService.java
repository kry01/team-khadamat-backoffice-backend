package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretRole;
import ma.gov.finances.fos.backendprestation.repository.GestionnaireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class PretUserService {

    private final GestionnaireRepository gestionnaireRepository;
    private final PasswordEncoder passwordEncoder;
    private final PretRoleService roleService;
    private final PretReferentielService referentielService;

    public PretUserService(
            GestionnaireRepository gestionnaireRepository,
            PasswordEncoder passwordEncoder,
            PretRoleService roleService,
            PretReferentielService referentielService
    ) {
        this.gestionnaireRepository = gestionnaireRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
        this.referentielService = referentielService;
    }

    public List<PretUserResponse> search(String query, String status) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String st = status == null ? "all" : status.trim().toLowerCase(Locale.ROOT);

        return gestionnaireRepository.findAll().stream()
                .filter(g -> {
                    if ("active".equals(st) && !g.isActif()) return false;
                    if ("inactive".equals(st) && g.isActif()) return false;
                    if (q.isEmpty()) return true;
                    return containsIgnoreCase(g.getUsername(), q)
                            || containsIgnoreCase(g.getNom(), q)
                            || containsIgnoreCase(g.getPrenom(), q)
                            || containsIgnoreCase(g.getEmail(), q)
                            || containsIgnoreCase(g.getMatricule(), q)
                            || containsIgnoreCase(g.getStructureCode(), q);
                })
                .sorted(Comparator.comparing(Gestionnaire::getId).reversed())
                .map(this::toResponse)
                .toList();
    }

    public PretUserResponse getById(Long id) {
        Gestionnaire entity = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Utilisateur introuvable."));
        return toResponse(entity);
    }

    @Transactional
    public PretUserResponse create(CreatePretUserRequest request) {
        String username = request.username().trim();
        String matricule = request.matricule().trim();

        if (gestionnaireRepository.existsByUsername(username)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_USERNAME", "L'identifiant '" + username + "' est déjà utilisé.");
        }
        if (gestionnaireRepository.existsByMatricule(matricule)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_MATRICULE", "Le matricule '" + matricule + "' existe déjà.");
        }

        Gestionnaire g = new Gestionnaire();
        g.setMatricule(matricule);
        g.setNom(request.nom().trim());
        g.setPrenom(request.prenom().trim());
        g.setUsername(username);
        g.setPassword(passwordEncoder.encode(request.password()));
        g.setEmail(blankToNull(request.email()));
        g.setProfil(request.profil());
        g.setStructureCode(normalizeStructureCode(request.structureCode()));
        g.setNiveauIntervention(validateNiveau(request.niveauIntervention()));
        g.setActif(true);
        g.setTentativesEchec(0);
        g.setDateCreation(LocalDateTime.now());

        Gestionnaire saved = gestionnaireRepository.save(g);
        roleService.assignRolesToUser(saved.getId(), request.roleIds(), saved.getProfil());
        return toResponse(saved);
    }

    @Transactional
    public PretUserResponse update(Long id, UpdatePretUserRequest request) {
        Gestionnaire g = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Utilisateur introuvable."));

        g.setNom(request.nom().trim());
        g.setPrenom(request.prenom().trim());
        g.setEmail(blankToNull(request.email()));
        g.setProfil(request.profil());
        g.setStructureCode(normalizeStructureCode(request.structureCode()));
        g.setNiveauIntervention(validateNiveau(request.niveauIntervention()));
        g.setDateModification(LocalDateTime.now());

        Gestionnaire saved = gestionnaireRepository.save(g);
        if (request.roleIds() != null) {
            roleService.assignRolesToUser(saved.getId(), request.roleIds(), saved.getProfil());
        }
        return toResponse(saved);
    }

    @Transactional
    public PretUserResponse setActif(Long id, boolean actif) {
        Gestionnaire g = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Utilisateur introuvable."));
        g.setActif(actif);
        g.setDateModification(LocalDateTime.now());
        return toResponse(gestionnaireRepository.save(g));
    }

    @Transactional
    public PretUserResponse resetPassword(Long id, ResetPretUserPasswordRequest request) {
        Gestionnaire g = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Utilisateur introuvable."));
        g.setPassword(passwordEncoder.encode(request.nouveauPassword()));
        g.setTentativesEchec(0);
        g.setVerrouJusqua(null);
        g.setDateModification(LocalDateTime.now());
        return toResponse(gestionnaireRepository.save(g));
    }

    private PretUserResponse toResponse(Gestionnaire g) {
        String fullName = ((g.getPrenom() != null ? g.getPrenom() : "") + " " + (g.getNom() != null ? g.getNom() : "")).trim();
        List<PretRole> roles = roleService.getRolesForUser(g.getId(), g.getProfil());
        String structCode = normalizeStructureCode(g.getStructureCode());
        String structLabel = structCode != null
                ? referentielService.getStructureLabelMap().getOrDefault(structCode, structCode)
                : null;
        return new PretUserResponse(
                g.getId(),
                g.getMatricule(),
                g.getNom(),
                g.getPrenom(),
                fullName.isEmpty() ? g.getUsername() : fullName,
                g.getUsername(),
                g.getEmail(),
                g.getProfil(),
                g.getProfil() != null ? g.getProfil().getLibelle() : "",
                g.isActif(),
                g.getDateCreation(),
                g.getDerniereConnexion(),
                roles.stream().map(PretRole::getId).toList(),
                roles.stream().map(PretRole::getName).toList(),
                structCode,
                structLabel,
                g.getNiveauIntervention()
        );
    }

    private static String normalizeStructureCode(String code) {
        if (code == null || code.isBlank()) return null;
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private static Integer validateNiveau(Integer niveau) {
        if (niveau == null) return null;
        if (niveau != 1 && niveau != 2) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_INTERVENTION_LEVEL",
                    "Le niveau d'intervention doit être 1 (Instruction / validation individuelle) ou 2 (Supervision / transmission DAF).");
        }
        return niveau;
    }

    private static boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
