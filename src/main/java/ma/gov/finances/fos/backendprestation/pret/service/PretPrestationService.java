package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestationVersion;
import ma.gov.finances.fos.backendprestation.pret.model.PretTypePrestation;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationVersionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretTypePrestationRepository;
import org.springframework.http.HttpStatus;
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
    private final PretParametricConfigHelper configHelper;

    public PretPrestationService(
            PretPrestationRepository prestationRepository,
            PretTypePrestationRepository typeRepository,
            PretPrestationVersionRepository versionRepository,
            PretParametricConfigHelper configHelper
    ) {
        this.prestationRepository = prestationRepository;
        this.typeRepository = typeRepository;
        this.versionRepository = versionRepository;
        this.configHelper = configHelper;
    }

    public List<PrestationResponse> listAll() {
        Map<Long, PretTypePrestation> typeMap = new HashMap<>();
        typeRepository.findAllByOrderByIdAsc().forEach(t -> typeMap.put(t.getId(), t));

        return prestationRepository.findAllByOrderByDisplayOrderAscIdAsc().stream()
                .map(p -> toResponse(p, typeMap.get(p.getTypeId())))
                .toList();
    }

    public PrestationResponse getById(Long id) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        PretTypePrestation type = typeRepository.findById(entity.getTypeId()).orElse(null);
        return toResponse(entity, type);
    }

    /**
     * Crée une prestation et sa version brouillon initiale (ex: 2026.1) en héritant automatiquement
     * de l'intégralité du paramétrage du type de prestation sélectionné.
     */
    @Transactional
    public PrestationResponse create(SavePrestationRequest request) {
        PretTypePrestation type = typeRepository.findById(request.typeId())
                .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "TYPE_NOT_FOUND", "Le type de prestation sélectionné est introuvable."));

        if (type.isArchived()) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_ARCHIVED",
                    "Impossible de créer une prestation à partir d'un type archivé.");
        }

        String normalizedCode = request.code().trim().toUpperCase();
        if (prestationRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_PRESTATION_CODE",
                    "Une prestation avec le code '" + normalizedCode + "' existe déjà.");
        }

        if (!type.isPreviouslyUsed()) {
            type.setPreviouslyUsed(true);
            typeRepository.save(type);
        }

        PretPrestation entity = new PretPrestation();
        applyFields(entity, request, normalizedCode);
        entity.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestation saved = prestationRepository.saveAndFlush(entity);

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

        ParametricConfigDto inheritedCfg = configHelper.readTemplateConfig(
                type.getTemplateConfigJson(),
                saved.getLabel(),
                saved.getDescription()
        );
        configHelper.applyConfigToVersion(savedDraft, inheritedCfg, true);
        if (saved.getDescription() != null && !saved.getDescription().isBlank()) {
            savedDraft.setDescription(saved.getDescription());
            versionRepository.saveAndFlush(savedDraft);
        }

        return toResponse(saved, type);
    }

    @Transactional
    public PrestationResponse update(Long id, SavePrestationRequest request) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));

        Long oldTypeId = entity.getTypeId();
        PretTypePrestation newType = typeRepository.findById(request.typeId())
                .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "TYPE_NOT_FOUND", "Le type de prestation sélectionné est introuvable."));

        boolean typeChanged = !newType.getId().equals(oldTypeId);
        if (typeChanged && newType.isArchived()) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_ARCHIVED",
                    "Impossible d'affecter un type de prestation archivé.");
        }

        String normalizedCode = request.code().trim().toUpperCase();
        prestationRepository.findByCodeIgnoreCase(normalizedCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_PRESTATION_CODE",
                            "Une prestation avec le code '" + normalizedCode + "' existe déjà.");
                });

        applyFields(entity, request, normalizedCode);
        PretPrestation saved = prestationRepository.saveAndFlush(entity);

        if (!newType.isPreviouslyUsed()) {
            newType.setPreviouslyUsed(true);
            typeRepository.save(newType);
        }

        if (typeChanged && Boolean.TRUE.equals(request.applyNewTypeConfig())) {
            ParametricConfigDto newCfg = configHelper.readTemplateConfig(
                    newType.getTemplateConfigJson(),
                    saved.getLabel(),
                    saved.getDescription()
            );
            List<PretPrestationVersion> versions = versionRepository.findByPrestationIdOrderByIdDesc(saved.getId());
            for (PretPrestationVersion v : versions) {
                configHelper.applyConfigToVersion(v, newCfg, true);
            }
        }

        String autoArchivedTypeLabel = null;
        if (typeChanged && oldTypeId != null) {
            long remainingOnOld = prestationRepository.countByTypeId(oldTypeId);
            if (remainingOnOld == 0) {
                PretTypePrestation oldType = typeRepository.findById(oldTypeId).orElse(null);
                if (oldType != null && !oldType.isArchived()) {
                    oldType.setArchived(true);
                    oldType.setArchivedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
                    oldType.setPreviouslyUsed(true);
                    typeRepository.saveAndFlush(oldType);
                    autoArchivedTypeLabel = oldType.getLabel();
                }
            }
        }

        return toResponse(saved, newType, autoArchivedTypeLabel);
    }

    @Transactional
    public PrestationResponse toggleActive(Long id) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        entity.setActive(!entity.isActive());
        PretPrestation saved = prestationRepository.save(entity);
        PretTypePrestation type = typeRepository.findById(saved.getTypeId()).orElse(null);
        return toResponse(saved, type);
    }

    @Transactional
    public void delete(Long id) {
        PretPrestation entity = prestationRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));

        List<PretPrestationVersion> versions = versionRepository.findByPrestationIdOrderByIdDesc(id);
        for (PretPrestationVersion v : versions) {
            configHelper.deleteAllChildrenOfVersion(v.getId());
        }
        versionRepository.deleteByPrestationId(id);
        versionRepository.flush();
        prestationRepository.delete(entity);
    }

    // ===== VERSIONS & PARAMÉTRAGE COMPLET (ISOLÉ DU TYPE PARENT) =====

    public VersionDetailResponse getVersionDetail(Long versionId) {
        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));
        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        PretTypePrestation type = typeRepository.findById(prestation.getTypeId()).orElse(null);
        return buildVersionDetail(prestation, type, pv);
    }

    /**
     * Enregistre le paramétrage complet d'une version de prestation.
     * Les modifications, ajouts ou suppressions restent strictement locaux à cette prestation
     * et n'affectent jamais le type de prestation parent.
     */
    @Transactional
    public VersionDetailResponse saveVersionFullConfig(Long versionId, SaveVersionFullRequest request) {
        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));

        if (pv.getVersionLock() != null && request.versionLock() != null && !pv.getVersionLock().equals(request.versionLock())) {
            throw new PretApiException(HttpStatus.CONFLICT, "VERSION_CONFLICT",
                    "Cette version a été modifiée entre-temps par un autre utilisateur. Veuillez recharger la page.");
        }

        configHelper.applyConfigToVersion(pv, request.config(), false);

        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        PretTypePrestation type = typeRepository.findById(prestation.getTypeId()).orElse(null);
        PretPrestationVersion refreshed = versionRepository.findById(versionId).orElse(pv);
        return buildVersionDetail(prestation, type, refreshed);
    }

    @Transactional
    public VersionDetailResponse createDraftVersion(Long prestationId, CreateVersionRequest request) {
        PretPrestation prestation = prestationRepository.findById(prestationId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        PretTypePrestation type = typeRepository.findById(prestation.getTypeId()).orElse(null);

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
        } else {
            sourceConfig = configHelper.readTemplateConfig(
                    type != null ? type.getTemplateConfigJson() : null,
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
        return buildVersionDetail(prestation, type, refreshed);
    }

    @Transactional
    public VersionDetailResponse changeVersionStatus(Long versionId, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!VALID_VERSION_STATUSES.contains(normalized)) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_STATUS",
                    "Statut de version invalide (valeurs autorisées : BROUILLON, PUBLIEE, CLOTUREE).");
        }

        PretPrestationVersion pv = versionRepository.findById(versionId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "VERSION_NOT_FOUND", "Version de prestation introuvable."));

        if ("PUBLIEE".equals(normalized)) {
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

        PretPrestation prestation = prestationRepository.findById(pv.getPrestationId())
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "PRESTATION_NOT_FOUND", "Prestation introuvable."));
        PretTypePrestation type = typeRepository.findById(prestation.getTypeId()).orElse(null);
        return buildVersionDetail(prestation, type, saved);
    }

    private VersionDetailResponse buildVersionDetail(
            PretPrestation prestation,
            PretTypePrestation type,
            PretPrestationVersion pv
    ) {
        List<VersionSummaryResponse> siblings = versionRepository.findByPrestationIdOrderByIdDesc(prestation.getId())
                .stream()
                .map(configHelper::toVersionSummary)
                .toList();

        return new VersionDetailResponse(
                prestation.getId(),
                pv.getId(),
                pv.getVersionLock() != null ? pv.getVersionLock() : 0L,
                prestation.getTypeId(),
                type != null ? type.getCode() : "PRETS",
                type != null ? type.getLabel() : "Non défini",
                prestation.getCode(),
                prestation.getLabel(),
                prestation.getLabelAr(),
                pv.getVersionNumber(),
                pv.getStatus(),
                configHelper.readConfigFromVersion(pv),
                siblings
        );
    }

    private void applyFields(PretPrestation entity, SavePrestationRequest request, String normalizedCode) {
        entity.setTypeId(request.typeId());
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
        entity.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : 1);
        entity.setActive(request.active());
    }

    private PrestationResponse toResponse(PretPrestation p, PretTypePrestation type) {
        return toResponse(p, type, null);
    }

    private PrestationResponse toResponse(PretPrestation p, PretTypePrestation type, String autoArchivedTypeLabel) {
        List<VersionSummaryResponse> versions = versionRepository.findByPrestationIdOrderByIdDesc(p.getId())
                .stream()
                .map(configHelper::toVersionSummary)
                .toList();

        return new PrestationResponse(
                p.getId(),
                p.getVersion(),
                p.getTypeId(),
                type != null ? type.getCode() : "PRETS",
                type != null ? type.getLabel() : "Non défini",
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
                autoArchivedTypeLabel
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
