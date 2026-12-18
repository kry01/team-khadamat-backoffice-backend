package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretTypePrestation;
import ma.gov.finances.fos.backendprestation.pret.repository.PretTypePrestationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PretTypePrestationService {

    private final PretTypePrestationRepository typeRepository;
    private final PretParametricConfigHelper configHelper;

    public PretTypePrestationService(
            PretTypePrestationRepository typeRepository,
            PretParametricConfigHelper configHelper
    ) {
        this.typeRepository = typeRepository;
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

        ParametricConfigDto cfg = request.templateConfig() != null
                ? configHelper.normalizeConfig(request.templateConfig())
                : configHelper.defaultTemplateConfig(entity.getLabel(), entity.getDescription());
        entity.setTemplateConfigJson(configHelper.writeTemplateConfig(cfg));

        return toResponse(typeRepository.save(entity));
    }

    /**
     * Modification directe d'un modèle (type de prestation).
     * Comme les prestations sont totalement isolées des modèles, cette modification n'affecte aucune prestation existante.
     */
    @Transactional
    public TypePrestationResponse update(Long id, SaveTypePrestationRequest request) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));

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

        return toResponse(typeRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        PretTypePrestation entity = typeRepository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "TYPE_NOT_FOUND", "Type de prestation introuvable."));
        typeRepository.delete(entity);
    }

    private TypePrestationResponse toResponse(PretTypePrestation entity) {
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
                cfg.frontSteps() != null ? cfg.frontSteps().size() : 0,
                cfg.workflowSteps() != null ? cfg.workflowSteps().size() : 0,
                cfg.customParameters() != null ? cfg.customParameters().size() : 0,
                cfg.eligibilityRules() != null ? cfg.eligibilityRules().size() : 0,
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
