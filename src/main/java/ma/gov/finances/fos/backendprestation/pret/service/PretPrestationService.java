package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestationVersion;
import ma.gov.finances.fos.backendprestation.pret.model.PretTypePrestation;
import ma.gov.finances.fos.backendprestation.pret.repository.PretDemandeRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationVersionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretTypePrestationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class PretPrestationService {

    private static final Set<String> VALID_VERSION_STATUSES = Set.of("BROUILLON", "PUBLIEE", "CLOTUREE");

    private final PretPrestationRepository prestationRepository;
    private final PretTypePrestationRepository typeRepository;
    private final PretPrestationVersionRepository versionRepository;
    private final PretDemandeRepository demandeRepository;
    private final PretParametricConfigHelper configHelper;
    private final PretRoleService roleService;
    private final PretReferentielService referentielService;

    public PretPrestationService(
            PretPrestationRepository prestationRepository,
            PretTypePrestationRepository typeRepository,
            PretPrestationVersionRepository versionRepository,
            PretDemandeRepository demandeRepository,
            PretParametricConfigHelper configHelper,
            PretRoleService roleService,
            PretReferentielService referentielService
    ) {
        this.prestationRepository = prestationRepository;
        this.typeRepository = typeRepository;
        this.versionRepository = versionRepository;
        this.demandeRepository = demandeRepository;
        this.configHelper = configHelper;
        this.roleService = roleService;
        this.referentielService = referentielService;
    }

    public List<PrestationResponse> listAll(Authentication auth) {
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        Map<String, String> structureLabels = referentielService.getStructureLabelMap();
        return prestationRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .filter(p -> access == null || roleService.canAccessStructure(access, p.getStructureCode()))
                .map(p -> toResponse(p, structureLabels))
                .toList();
    }

    public PrestationResponse getById(Long id, Authentication auth) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
            roleService.assertCanAccessStructure(access, entity.getStructureCode(), "cette prestation");
        }
        return toResponse(entity);
    }

    /**
     * Crée une prestation et sa version brouillon initiale (ex: 2026.1) en copiant une seule fois
     * la configuration du modèle (type template) choisi. Aucun lien n'est conservé avec le modèle.
     */
    @Transactional
    public PrestationResponse create(SavePrestationRequest request, Authentication auth) {
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        PretTypePrestation template = null;
        if (request.templateTypeId() != null) {
            template = typeRepository.findById(request.templateTypeId())
                    .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "TYPE_NOT_FOUND",
                            "Le modèle (type template) sélectionné est introuvable."));
        }

        String normalizedCode = request.code().trim().toUpperCase();
        if (prestationRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_PRESTATION_CODE",
                    "Une prestation avec le code '" + normalizedCode + "' existe déjà.");
        }
        String normalizedPrefix = normalizeDossierPrefix(request.dossierPrefix());
        if (normalizedPrefix != null && prestationRepository.existsByDossierPrefixIgnoreCase(normalizedPrefix)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_DOSSIER_PREFIX",
                    "Le préfixe de numérotation '" + normalizedPrefix + "' est déjà utilisé par une autre prestation.");
        }
        if (request.dossierStartNumber() != null && request.dossierStartNumber() < 1) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_START_NUMBER",
                    "Le numéro de départ doit être supérieur ou égal à 1.");
        }

        PretPrestation entity = new PretPrestation();
        int requestedOrder = (request.displayOrder() != null && request.displayOrder() > 0)
                ? request.displayOrder()
                : (int) prestationRepository.count() + 1;
        applyFields(entity, request, normalizedCode, access);
        entity.setDisplayOrder(requestedOrder);
        entity.setTemplateLabel(template != null ? template.getLabel() : "Personnalisé");
        entity.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestation saved = prestationRepository.saveAndFlush(entity);
        reorderPrestations(saved, requestedOrder);

        int year = LocalDate.now().getYear();
        PretPrestationVersion draft = new PretPrestationVersion();
        draft.setPrestationId(saved.getId());
        draft.setVersionNumber(year + ".1");
        draft.setCampaignTitle(saved.getLabel() + " " + year);
        draft.setCampaignTitleAr(saved.getLabelAr());
        draft.setDescription(saved.getDescription());
        draft.setDescriptionAr(saved.getDescriptionAr());
        draft.setStatus("BROUILLON");
        draft.setAnnualRate(BigDecimal.ZERO);
        draft.setAllowWithdrawal(true);
        draft.setWithdrawalStatuses("ENVOYE");
        draft.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestationVersion savedDraft = versionRepository.saveAndFlush(draft);

        ParametricConfigDto initialCfg = template != null
                ? configHelper.readTemplateConfig(template.getTemplateConfigJson(), saved.getLabel(), saved.getDescription())
                : configHelper.defaultTemplateConfig(saved.getLabel(), saved.getDescription());
        configHelper.applyConfigToVersion(savedDraft, initialCfg, true);
        if (saved.getDescription() != null && !saved.getDescription().isBlank()) {
            savedDraft.setDescription(saved.getDescription());
            versionRepository.saveAndFlush(savedDraft);
        }

        return toResponse(saved);
    }

    @Transactional
    public PrestationResponse update(Long id, SavePrestationRequest request, Authentication auth) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        if (access != null) {
            roleService.assertCanAccessStructure(access, entity.getStructureCode(), "cette prestation");
        }

        String normalizedCode = request.code().trim().toUpperCase();
        prestationRepository.findByCodeIgnoreCase(normalizedCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_PRESTATION_CODE",
                            "Une prestation avec le code '" + normalizedCode + "' existe déjà.");
                });
        String normalizedPrefix = normalizeDossierPrefix(request.dossierPrefix());
        if (normalizedPrefix != null && prestationRepository.existsByDossierPrefixIgnoreCaseAndIdNot(normalizedPrefix, id)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_DOSSIER_PREFIX",
                    "Le préfixe de numérotation '" + normalizedPrefix + "' est déjà utilisé par une autre prestation.");
        }
        if (request.dossierStartNumber() != null && request.dossierStartNumber() < 1) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_START_NUMBER",
                    "Le numéro de départ doit être supérieur ou égal à 1.");
        }

        int requestedOrder = (request.displayOrder() != null && request.displayOrder() > 0)
                ? request.displayOrder()
                : (entity.getDisplayOrder() != null && entity.getDisplayOrder() > 0 ? entity.getDisplayOrder() : 1);
        applyFields(entity, request, normalizedCode, access);
        entity.setDisplayOrder(requestedOrder);
        PretPrestation saved = prestationRepository.saveAndFlush(entity);
        reorderPrestations(saved, requestedOrder);
        return toResponse(saved);
    }

    @Transactional
    public PrestationResponse toggleActive(Long id, Authentication auth) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), entity.getStructureCode(), "cette prestation");
        }
        entity.setActive(!entity.isActive());
        PretPrestation saved = prestationRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id, Authentication auth) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), entity.getStructureCode(), "cette prestation");
        }

        List<PretPrestationVersion> versions = versionRepository.findByPrestationIdOrderByIdDesc(id);
        boolean hasPublishedVersion = versions.stream().anyMatch(this::wasEverPublished);
        if (hasPublishedVersion) {
            throw new PretApiException(
                    HttpStatus.CONFLICT,
                    "PRESTATION_HAS_PUBLISHED_VERSION",
                    "Suppression refusée : cette prestation possède une version déjà publiée. Utilisez « Masquer » (désactiver) à la place."
            );
        }

        List<Long> versionIds = versions.stream().map(PretPrestationVersion::getId).toList();
        long demandesCount = versionIds.isEmpty() ? 0 : demandeRepository.countByVersionIdIn(versionIds);
        if (demandesCount > 0) {
            throw new PretApiException(
                    HttpStatus.CONFLICT,
                    "PRESTATION_HAS_DEMANDES",
                    "Suppression refusée : " + demandesCount + " demande(s) existent pour cette prestation. Utilisez « Masquer » (désactiver) à la place."
            );
        }

        for (PretPrestationVersion v : versions) {
            configHelper.deleteAllChildrenOfVersion(v.getId());
        }
        versionRepository.deleteByPrestationId(id);
        versionRepository.flush();
        prestationRepository.delete(entity);
        prestationRepository.flush();
        normalizeDisplayOrders();
    }

    private boolean wasEverPublished(PretPrestationVersion v) {
        if (v == null) return false;
        if (v.getPublishedAtUtc() != null) return true;
        String st = v.getStatus() != null ? v.getStatus().trim().toUpperCase(Locale.ROOT) : "";
        return "PUBLIEE".equals(st) || "CLOTUREE".equals(st);
    }

    // ===== VERSIONS & PARAMÉTRAGE COMPLET (TOTALEMENT ISOLÉ DES MODÈLES) =====

    public VersionDetailResponse getVersionDetail(Long versionId, Authentication auth) {
        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));
        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), prestation.getStructureCode(), "cette prestation");
        }
        return buildVersionDetail(prestation, pv);
    }

    @Transactional
    public VersionDetailResponse saveVersionFullConfig(Long versionId, SaveVersionFullRequest request, Authentication auth) {
        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));

        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), prestation.getStructureCode(), "cette prestation");
        }

        if ("PUBLIEE".equalsIgnoreCase(pv.getStatus()) && prestation.isActive()) {
            throw new PretApiException(HttpStatus.CONFLICT, "PRESTATION_PUBLISHED_ACTIVE",
                    "Cette prestation est publiée et active. Désactivez-la d’abord pour modifier son paramétrage ou son budget.");
        }

        if (pv.getVersionLock() != null && request.versionLock() != null && !pv.getVersionLock().equals(request.versionLock())) {
            throw new PretApiException(HttpStatus.CONFLICT, "VERSION_CONFLICT",
                    "Cette version a été modifiée entre-temps par un autre utilisateur. Veuillez recharger la page.");
        }

        configHelper.applyConfigToVersion(pv, request.config(), false);

        PretPrestationVersion refreshed = versionRepository.findById(versionId).orElse(pv);
        return buildVersionDetail(prestation, refreshed);
    }

    @Transactional
    public VersionDetailResponse createDraftVersion(Long prestationId, CreateVersionRequest request, Authentication auth) {
        PretPrestation prestation = prestationRepository.findById(prestationId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), prestation.getStructureCode(), "cette prestation");
        }

        String verNum = request.versionNumber().trim();
        if (versionRepository.existsByPrestationIdAndVersionNumberIgnoreCase(prestationId, verNum)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_VERSION_NUMBER",
                    "La version '" + verNum + "' existe déjà pour cette prestation.");
        }

        ParametricConfigDto sourceConfig;
        if (request.cloneFromVersionId() != null) {
            PretPrestationVersion sourceVer = versionRepository.findById(request.cloneFromVersionId())
                    .filter(v -> v.getPrestationId().equals(prestationId))
                    .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "SOURCE_VERSION_NOT_FOUND",
                            "La version source à cloner est introuvable."));
            sourceConfig = configHelper.readConfigFromVersion(sourceVer);
        } else if (request.templateTypeId() != null) {
            PretTypePrestation template = typeRepository.findById(request.templateTypeId())
                    .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "TYPE_NOT_FOUND",
                            "Le modèle (type template) sélectionné est introuvable."));
            sourceConfig = configHelper.readTemplateConfig(
                    template.getTemplateConfigJson(),
                    prestation.getLabel(),
                    prestation.getDescription()
            );
        } else {
            sourceConfig = configHelper.defaultTemplateConfig(
                    prestation.getLabel(),
                    prestation.getDescription()
            );
        }

        PretPrestationVersion draft = new PretPrestationVersion();
        draft.setPrestationId(prestationId);
        draft.setVersionNumber(verNum);
        draft.setCampaignTitle(request.campaignTitle().trim());
        draft.setCampaignTitleAr(blankToNull(request.campaignTitleAr()));
        draft.setStatus("BROUILLON");
        draft.setAnnualRate(BigDecimal.ZERO);
        draft.setAllowWithdrawal(true);
        draft.setWithdrawalStatuses("ENVOYE");
        draft.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestationVersion savedDraft = versionRepository.saveAndFlush(draft);

        configHelper.applyConfigToVersion(savedDraft, sourceConfig, true);
        PretPrestationVersion refreshed = versionRepository.findById(savedDraft.getId()).orElse(savedDraft);
        return buildVersionDetail(prestation, refreshed);
    }

    @Transactional
    public VersionDetailResponse changeVersionStatus(Long versionId, String status, Authentication auth) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!VALID_VERSION_STATUSES.contains(normalized)) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_STATUS",
                    "Statut de version invalide (valeurs autorisées : BROUILLON, PUBLIEE, CLOTUREE).");
        }

        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));
        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        if (auth != null) {
            roleService.assertCanAccessStructure(roleService.getAccessForUsername(auth.getName()), prestation.getStructureCode(), "cette prestation");
        }

        if ("PUBLIEE".equals(normalized)) {
            if (pv.getEndDate() != null) {
                java.time.LocalTime closeTime = java.time.LocalTime.of(23, 59, 59);
                if (pv.getEndTime() != null && !pv.getEndTime().isBlank()) {
                    try {
                        closeTime = java.time.LocalTime.parse(pv.getEndTime().trim().substring(0, 5));
                    } catch (Exception ignored) {
                    }
                }
                java.time.LocalDateTime closeAt = java.time.LocalDateTime.of(pv.getEndDate(), closeTime);
                java.time.LocalDateTime nowCasa = java.time.LocalDateTime.now(java.time.ZoneId.of("Africa/Casablanca"));
                if (!nowCasa.isBefore(closeAt)) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "CAMPAIGN_ALREADY_CLOSED",
                            "Impossible de publier cette version : la date et l’heure de clôture sont déjà dépassées.");
                }
            }
            List<PretPrestationVersion> siblings = versionRepository.findByPrestationIdOrderByIdDesc(pv.getPrestationId());
            for (PretPrestationVersion sibling : siblings) {
                if (!sibling.getId().equals(versionId) && "PUBLIEE".equalsIgnoreCase(sibling.getStatus())) {
                    sibling.setStatus("CLOTUREE");
                    sibling.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
                    versionRepository.save(sibling);
                }
            }
            pv.setPublishedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        }

        pv.setStatus(normalized);
        pv.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestationVersion saved = versionRepository.saveAndFlush(pv);
        return buildVersionDetail(prestation, saved);
    }

    private VersionDetailResponse buildVersionDetail(PretPrestation prestation, PretPrestationVersion pv) {
        List<VersionSummaryResponse> siblings = versionRepository.findByPrestationIdOrderByIdDesc(prestation.getId())
                .stream()
                .map(configHelper::toVersionSummary)
                .toList();

        return new VersionDetailResponse(
                prestation.getId(),
                pv.getId(),
                pv.getVersionLock() != null ? pv.getVersionLock() : 0L,
                prestation.isActive(),
                prestation.getTemplateLabel() != null ? prestation.getTemplateLabel() : "Personnalisé",
                prestation.getCode(),
                prestation.getLabel(),
                prestation.getLabelAr(),
                pv.getVersionNumber(),
                pv.getStatus(),
                configHelper.readConfigFromVersion(pv),
                siblings
        );
    }

    private void applyFields(PretPrestation entity, SavePrestationRequest request, String normalizedCode, MyAccessResponse access) {
        entity.setCode(normalizedCode);
        entity.setLabel(request.label().trim());
        entity.setLabelAr(blankToNull(request.labelAr()));
        entity.setTagline(blankToNull(request.tagline()));
        entity.setTaglineAr(blankToNull(request.taglineAr()));
        entity.setDescription(blankToNull(request.description()));
        entity.setDescriptionAr(blankToNull(request.descriptionAr()));
        entity.setIcon(defaultIfBlank(request.icon(), "wallet"));
        entity.setColor(defaultIfBlank(request.color(), "pink"));
        entity.setBadge(blankToNull(request.badge()));
        entity.setBadgeAr(blankToNull(request.badgeAr()));
        entity.setDisplayOrder(request.displayOrder() != null && request.displayOrder() > 0 ? request.displayOrder() : 1);
        entity.setActive(request.active());

        String normalizedPrefix = normalizeDossierPrefix(request.dossierPrefix());
        entity.setDossierPrefix(normalizedPrefix);
        int startNum = request.dossierStartNumber() != null && request.dossierStartNumber() >= 1
                ? request.dossierStartNumber()
                : (entity.getDossierStartNumber() != null && entity.getDossierStartNumber() >= 1 ? entity.getDossierStartNumber() : 1);
        entity.setDossierStartNumber(startNum);

        if (access != null && !roleService.isGlobalStructureScope(access)) {
            List<String> allowed = access.allowedStructureCodes() != null ? access.allowedStructureCodes() : List.of();
            String requestedSc = blankToNull(request.structureCode());
            if (allowed.size() == 1) {
                entity.setStructureCode(allowed.get(0));
            } else if (allowed.size() > 1) {
                if (requestedSc != null && allowed.stream().anyMatch(c -> c.equalsIgnoreCase(requestedSc))) {
                    entity.setStructureCode(requestedSc.toUpperCase(Locale.ROOT));
                } else {
                    entity.setStructureCode(allowed.get(0));
                }
            } else {
                entity.setStructureCode(null);
            }
        } else {
            String sc = blankToNull(request.structureCode());
            entity.setStructureCode(sc != null ? sc.toUpperCase(Locale.ROOT) : null);
        }
    }

    /**
     * Place la prestation cible à la position demandée (1-based) et décale automatiquement
     * les autres prestations pour garantir des ordres d'affichage strictement uniques (1..N).
     */
    private void reorderPrestations(PretPrestation target, int requestedOrder) {
        List<PretPrestation> all = new ArrayList<>(prestationRepository.findAllByOrderByDisplayOrderAscIdAsc());
        all.removeIf(p -> Objects.equals(p.getId(), target.getId()));
        int insertIndex = Math.max(0, Math.min(requestedOrder - 1, all.size()));
        all.add(insertIndex, target);
        List<PretPrestation> modified = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            PretPrestation p = all.get(i);
            int expected = i + 1;
            if (!Objects.equals(p.getDisplayOrder(), expected)) {
                p.setDisplayOrder(expected);
                modified.add(p);
            }
        }
        if (!modified.isEmpty()) {
            prestationRepository.saveAllAndFlush(modified);
        }
    }

    private void normalizeDisplayOrders() {
        List<PretPrestation> all = prestationRepository.findAllByOrderByDisplayOrderAscIdAsc();
        List<PretPrestation> modified = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            PretPrestation p = all.get(i);
            int expected = i + 1;
            if (!Objects.equals(p.getDisplayOrder(), expected)) {
                p.setDisplayOrder(expected);
                modified.add(p);
            }
        }
        if (!modified.isEmpty()) {
            prestationRepository.saveAllAndFlush(modified);
        }
    }

    private PrestationResponse toResponse(PretPrestation p) {
        return toResponse(p, referentielService.getStructureLabelMap());
    }

    private PrestationResponse toResponse(PretPrestation p, Map<String, String> structureLabels) {
        List<PretPrestationVersion> versionEntities = versionRepository.findByPrestationIdOrderByIdDesc(p.getId());
        List<VersionSummaryResponse> versions = versionEntities.stream()
                .map(configHelper::toVersionSummary)
                .toList();
        List<Long> versionIds = versionEntities.stream().map(PretPrestationVersion::getId).toList();
        long demandesCount = versionIds.isEmpty() ? 0 : demandeRepository.countByVersionIdIn(versionIds);
        boolean hasPublished = versionEntities.stream().anyMatch(this::wasEverPublished);
        boolean deletable = !hasPublished && demandesCount == 0;
        String sc = blankToNull(p.getStructureCode());
        String scUpper = sc != null ? sc.toUpperCase(Locale.ROOT) : null;
        String sLabel = scUpper != null ? structureLabels.getOrDefault(scUpper, scUpper) : null;

        return new PrestationResponse(
                p.getId(),
                p.getVersion(),
                p.getTemplateLabel() != null ? p.getTemplateLabel() : "Personnalisé",
                p.getCode(),
                p.getLabel(),
                p.getLabelAr(),
                p.getTagline(),
                p.getTaglineAr(),
                p.getDescription(),
                p.getDescriptionAr(),
                p.getIcon(),
                p.getColor(),
                p.getBadge(),
                p.getBadgeAr(),
                p.getDisplayOrder(),
                p.isActive(),
                p.getCreatedAtUtc(),
                versions,
                demandesCount,
                deletable,
                scUpper,
                sLabel,
                p.getDossierPrefix(),
                p.getDossierStartNumber() != null ? p.getDossierStartNumber() : 1,
                p.getDossierLastSequence()
        );
    }

    private static String normalizeDossierPrefix(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String cleaned = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_-]", "");
        if (cleaned.isEmpty()) return null;
        return cleaned.length() > 20 ? cleaned.substring(0, 20) : cleaned;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
