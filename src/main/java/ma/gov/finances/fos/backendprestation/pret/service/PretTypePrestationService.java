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

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PretTypePrestationService {

    private final PretTypePrestationRepository typeRepository;
    private final PretPrestationRepository prestationRepository;
    private final PretPrestationVersionRepository versionRepository;
    private final PretParametricConfigHelper configHelper;

    public PretTypePrestationService(
            PretTypePrestationRepository typeRepository,
            PretPrestationRepository prestationRepository,
            PretPrestationVersionRepository versionRepository,
            PretParametricConfigHelper configHelper
    ) {
        this.typeRepository = typeRepository;
        this.prestationRepository = prestationRepository;
        this.versionRepository = versionRepository;
        this.configHelper = configHelper;
    }

    public List<TypePrestationResponse> listAll() {
        return typeRepository.findAllByOrderByIdAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public TypePrestationResponse getById(Long id) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));
        return toResponse(entity);
    }

    @Transactional
    public TypePrestationResponse create(SaveTypePrestationRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (typeRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_TYPE_CODE",
                    "Un type de prestation avec le code '" + normalizedCode + "' existe déjà.");
        }

        PretTypePrestation entity = new PretTypePrestation();
        entity.setCode(normalizedCode);
        entity.setLabel(request.label().trim());
        entity.setLabelAr(blankToNull(request.labelAr()));
        entity.setDescription(blankToNull(request.description()));
        entity.setIcon(defaultIfBlank(request.icon(), "wallet"));
        entity.setArchived(false);
        entity.setPreviouslyUsed(false);

        ParametricConfigDto cfg = request.templateConfig() != null
                ? configHelper.normalizeConfig(request.templateConfig())
                : configHelper.defaultTemplateConfig(entity.getLabel(), entity.getDescription());
        entity.setTemplateConfigJson(configHelper.writeTemplateConfig(cfg));

        return toResponse(typeRepository.save(entity));
    }

    /**
     * Cas 1 : Modification directe d'un type de prestation non encore lié à des prestations.
     */
    @Transactional
    public TypePrestationResponse updateUnlinked(Long id, SaveTypePrestationRequest request) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

        if (entity.isArchived()) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_ARCHIVED",
                    "Ce type de prestation est archivé et en lecture seule. Restaurez-le avant de le modifier.");
        }

        long linkedCount = prestationRepository.countByTypeId(id);
        if (linkedCount > 0) {
            throw new PretApiException(
                    HttpStatus.CONFLICT,
                    "TYPE_HAS_LINKED_PRESTATIONS",
                    "Ce type est déjà lié à " + linkedCount + " prestation(s). Choisissez d'appliquer les modifications aux prestations liées ou de dupliquer ce type."
            );
        }

        applyTypeFields(entity, id, request);
        return toResponse(typeRepository.save(entity));
    }

    /**
     * Cas 2A : Enregistrer les modifications sur le même type (sans créer de doublon)
     * et propager la configuration mise à jour sur toutes les prestations déjà liées.
     */
    @Transactional
    public TypePrestationResponse updateAndApplyToLinked(Long id, SaveTypePrestationRequest request) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

        if (entity.isArchived()) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_ARCHIVED",
                    "Ce type de prestation est archivé et en lecture seule. Restaurez-le avant de le modifier.");
        }

        ParametricConfigDto normalizedCfg = applyTypeFields(entity, id, request);
        PretTypePrestation saved = typeRepository.saveAndFlush(entity);

        List<PretPrestation> linkedPrestations = prestationRepository.findByTypeIdOrderByDisplayOrderAscIdAsc(id);
        for (PretPrestation prestation : linkedPrestations) {
            List<PretPrestationVersion> versions = versionRepository.findByPrestationIdOrderByIdDesc(prestation.getId());
            for (PretPrestationVersion version : versions) {
                configHelper.applyConfigToVersion(version, normalizedCfg, true);
            }
        }

        return toResponse(saved);
    }

    /**
     * Cas 2B : Dupliquer le type avec les nouvelles modifications en créant un nouveau type indépendant,
     * sans modifier l'ancien type ni les prestations qui lui sont déjà liées.
     */
    @Transactional
    public TypePrestationResponse duplicateAndSave(Long sourceId, DuplicateTypeRequest request) {
        PretTypePrestation source = typeRepository.findById(sourceId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation d'origine introuvable."));

        String normalizedCode = request.code().trim().toUpperCase();
        if (typeRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_TYPE_CODE",
                    "Un type de prestation avec le code '" + normalizedCode + "' existe déjà.");
        }

        PretTypePrestation copy = new PretTypePrestation();
        copy.setCode(normalizedCode);
        copy.setLabel(request.label().trim());
        copy.setLabelAr(blankToNull(request.labelAr()));
        copy.setDescription(blankToNull(request.description()));
        copy.setIcon(defaultIfBlank(request.icon(), source.getIcon() != null ? source.getIcon() : "wallet"));
        copy.setArchived(false);
        copy.setPreviouslyUsed(false);

        ParametricConfigDto cfg = request.templateConfig() != null
                ? configHelper.normalizeConfig(request.templateConfig())
                : configHelper.readTemplateConfig(source.getTemplateConfigJson(), copy.getLabel(), copy.getDescription());
        copy.setTemplateConfigJson(configHelper.writeTemplateConfig(cfg));

        return toResponse(typeRepository.save(copy));
    }

    /** Archive manuellement un type de prestation non rattaché à des prestations actives. */
    @Transactional
    public TypePrestationResponse archive(Long id) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

        if (prestationRepository.existsByTypeId(id)) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_IN_USE",
                    "Ce type est encore rattaché à une ou plusieurs prestations. Réaffectez-les vers un autre type avant d'archiver celui-ci.");
        }

        entity.setArchived(true);
        if (entity.getArchivedAtUtc() == null) {
            entity.setArchivedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        }
        return toResponse(typeRepository.save(entity));
    }

    /** Restaure un type de prestation archivé afin de le réutiliser ou le modifier. */
    @Transactional
    public TypePrestationResponse restore(Long id) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

        entity.setArchived(false);
        entity.setArchivedAtUtc(null);
        return toResponse(typeRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

        if (prestationRepository.existsByTypeId(id)) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_IN_USE",
                    "Ce type est utilisé par une ou plusieurs prestations et ne peut pas être supprimé.");
        }
        if (entity.isArchived()) {
            throw new PretApiException(HttpStatus.CONFLICT, "TYPE_ARCHIVED",
                    "Un type archivé est conservé pour la traçabilité et ne peut pas être supprimé.");
        }

        typeRepository.delete(entity);
    }

    private ParametricConfigDto applyTypeFields(PretTypePrestation entity, Long id, SaveTypePrestationRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        typeRepository.findByCodeIgnoreCase(normalizedCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_TYPE_CODE",
                            "Un type de prestation avec le code '" + normalizedCode + "' existe déjà.");
                });

        entity.setCode(normalizedCode);
        entity.setLabel(request.label().trim());
        entity.setLabelAr(blankToNull(request.labelAr()));
        entity.setDescription(blankToNull(request.description()));
        entity.setIcon(defaultIfBlank(request.icon(), "wallet"));

        ParametricConfigDto normalizedCfg = request.templateConfig() != null
                ? configHelper.normalizeConfig(request.templateConfig())
                : configHelper.readTemplateConfig(entity.getTemplateConfigJson(), entity.getLabel(), entity.getDescription());
        entity.setTemplateConfigJson(configHelper.writeTemplateConfig(normalizedCfg));
        return normalizedCfg;
    }

    private TypePrestationResponse toResponse(PretTypePrestation entity) {
        List<PretPrestation> linked = prestationRepository.findByTypeIdOrderByDisplayOrderAscIdAsc(entity.getId());
        List<LinkedPrestationBrief> linkedBriefs = linked.stream()
                .map(p -> new LinkedPrestationBrief(p.getId(), p.getCode(), p.getLabel()))
                .toList();

        ParametricConfigDto cfg = configHelper.readTemplateConfig(
                entity.getTemplateConfigJson(),
                entity.getLabel(),
                entity.getDescription()
        );

        return new TypePrestationResponse(
                entity.getId(),
                entity.getCode(),
                entity.getLabel(),
                entity.getLabelAr(),
                entity.getDescription(),
                entity.getIcon(),
                entity.isArchived(),
                entity.getArchivedAtUtc(),
                entity.isPreviouslyUsed() || !linkedBriefs.isEmpty(),
                linkedBriefs.size(),
                linkedBriefs,
                cfg.frontSteps().size(),
                cfg.workflowSteps().size(),
                cfg.customParameters().size(),
                cfg.eligibilityRules().size(),
                cfg
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
