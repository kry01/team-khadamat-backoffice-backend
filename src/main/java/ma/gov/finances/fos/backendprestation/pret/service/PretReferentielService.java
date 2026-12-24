package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import ma.gov.finances.fos.backendprestation.pret.model.PretReferentiel;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretReferentielRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class PretReferentielService {

    private static final Set<String> VALID_LISTS = Set.of(
            PretReferentielInitializer.LIST_RULE_TYPE,
            PretReferentielInitializer.LIST_RULE_VALUE,
            PretReferentielInitializer.LIST_ECHELLE,
            PretReferentielInitializer.LIST_CHARGE_TYPE,
            PretReferentielInitializer.LIST_FRONT_STEP_TYPE,
            PretReferentielInitializer.LIST_WORKFLOW_ROLE,
            PretReferentielInitializer.LIST_REJECTION_REASON,
            PretReferentielInitializer.LIST_STRUCTURE_METIER
    );

    private final PretReferentielRepository repository;
    private final PretPrestationRepository prestationRepository;

    public PretReferentielService(
            PretReferentielRepository repository,
            PretPrestationRepository prestationRepository
    ) {
        this.repository = repository;
        this.prestationRepository = prestationRepository;
    }

    public ReferentielCatalogResponse getCatalog() {
        List<PretReferentiel> ruleTypes = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_RULE_TYPE);
        List<PretReferentiel> allRuleValues = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_RULE_VALUE);
        List<PretReferentiel> echelles = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_ECHELLE);
        List<PretReferentiel> chargeTypes = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_CHARGE_TYPE);
        List<PretReferentiel> frontStepTypes = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_FRONT_STEP_TYPE);
        List<PretReferentiel> workflowRoles = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_WORKFLOW_ROLE);
        List<PretReferentiel> rejectionReasons = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_REJECTION_REASON);
        List<PretReferentiel> structuresMetier = repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_STRUCTURE_METIER);

        Map<String, List<ReferentielItemResponse>> valuesByParent = new LinkedHashMap<>();
        for (PretReferentiel v : allRuleValues) {
            String key = v.getParentCode() != null ? v.getParentCode() : "";
            valuesByParent.computeIfAbsent(key, k -> new ArrayList<>()).add(toItem(v));
        }

        List<RuleTypeReferentielResponse> groupedRules = ruleTypes.stream()
                .map(rt -> new RuleTypeReferentielResponse(
                        rt.getId(),
                        rt.getCode(),
                        rt.getLabel(),
                        rt.getLabelAr(),
                        rt.getDisplayOrder(),
                        rt.isActive(),
                        valuesByParent.getOrDefault(rt.getCode(), List.of())
                ))
                .toList();

        return new ReferentielCatalogResponse(
                groupedRules,
                echelles.stream().map(this::toItem).toList(),
                chargeTypes.stream().map(this::toItem).toList(),
                frontStepTypes.stream().map(this::toItem).toList(),
                workflowRoles.stream().map(this::toItem).toList(),
                rejectionReasons.stream().map(this::toItem).toList(),
                structuresMetier.stream().map(this::toItem).toList()
        );
    }

    public List<ReferentielItemResponse> listStructuresMetier() {
        return repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_STRUCTURE_METIER)
                .stream()
                .map(this::toItem)
                .toList();
    }

    public Map<String, String> getStructureLabelMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (PretReferentiel item : repository.findByListCodeOrderByDisplayOrderAscIdAsc(PretReferentielInitializer.LIST_STRUCTURE_METIER)) {
            if (item.getCode() != null) {
                map.put(item.getCode().trim().toUpperCase(Locale.ROOT), item.getLabel());
            }
        }
        return map;
    }

    @Transactional
    public ReferentielItemResponse create(SaveReferentielRequest req) {
        String listCode = req.listCode().trim().toUpperCase(Locale.ROOT);
        if (!VALID_LISTS.contains(listCode)) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_LIST_CODE", "Liste de paramètres inconnue.");
        }

        String parentCode = blankToNull(req.parentCode());
        if (PretReferentielInitializer.LIST_RULE_VALUE.equals(listCode)) {
            if (parentCode == null) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "MISSING_PARENT_RULE",
                        "Sélectionnez un type de règle de contrôle parent.");
            }
            repository.findByListCodeAndCodeIgnoreCase(PretReferentielInitializer.LIST_RULE_TYPE, parentCode)
                    .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "PARENT_RULE_NOT_FOUND",
                            "Le type de règle de contrôle parent est introuvable."));
        } else {
            parentCode = null;
        }

        String normalizedCode;
        if (PretReferentielInitializer.LIST_RULE_VALUE.equals(listCode) || PretReferentielInitializer.LIST_ECHELLE.equals(listCode)) {
            if (req.code() == null || req.code().isBlank()) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "MISSING_VALUE", "La valeur de référence est obligatoire.");
            }
            normalizedCode = req.code().trim();
        } else {
            normalizedCode = (req.code() == null || req.code().isBlank())
                    ? generateNextCode(listCode)
                    : req.code().trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        }

        if (parentCode != null) {
            if (repository.findByListCodeAndParentCodeAndCodeIgnoreCase(listCode, parentCode, normalizedCode).isPresent()) {
                throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_REF_VALUE",
                        "La valeur '" + normalizedCode + "' existe déjà pour cette règle.");
            }
        } else if (repository.findByListCodeAndCodeIgnoreCase(listCode, normalizedCode).isPresent()) {
            throw new PretApiException(HttpStatus.CONFLICT, "DUPLICATE_REF_CODE",
                    "Un élément avec le code '" + normalizedCode + "' existe déjà dans cette liste.");
        }

        List<PretReferentiel> siblings = parentCode != null
                ? repository.findByListCodeAndParentCodeOrderByDisplayOrderAscIdAsc(listCode, parentCode)
                : repository.findByListCodeOrderByDisplayOrderAscIdAsc(listCode);
        int nextOrder = req.displayOrder() != null && req.displayOrder() > 0
                ? req.displayOrder()
                : siblings.size() + 1;

        PretReferentiel entity = new PretReferentiel();
        entity.setListCode(listCode);
        entity.setParentCode(parentCode);
        entity.setCode(normalizedCode);
        entity.setLabel(req.label().trim());
        entity.setLabelAr(blankToNull(req.labelAr()));
        entity.setDisplayOrder(nextOrder);
        entity.setActive(req.active() == null || req.active());

        PretReferentiel saved = repository.save(entity);
        if (PretReferentielInitializer.LIST_STRUCTURE_METIER.equals(saved.getListCode()) && req.prestationIds() != null) {
            syncStructurePrestations(saved.getCode(), req.prestationIds());
        }
        return toItem(saved);
    }

    @Transactional
    public ReferentielItemResponse update(Long id, UpdateReferentielRequest req) {
        PretReferentiel entity = repository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "REF_NOT_FOUND", "Élément introuvable."));

        entity.setLabel(req.label().trim());
        entity.setLabelAr(blankToNull(req.labelAr()));
        if (req.displayOrder() != null && req.displayOrder() > 0) {
            entity.setDisplayOrder(req.displayOrder());
        }
        if (req.active() != null) {
            entity.setActive(req.active());
        }
        PretReferentiel saved = repository.save(entity);
        if (PretReferentielInitializer.LIST_STRUCTURE_METIER.equals(saved.getListCode()) && req.prestationIds() != null) {
            syncStructurePrestations(saved.getCode(), req.prestationIds());
        }
        return toItem(saved);
    }

    @Transactional
    public void delete(Long id) {
        PretReferentiel entity = repository.findById(id)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "REF_NOT_FOUND", "Élément introuvable."));

        if (PretReferentielInitializer.LIST_RULE_TYPE.equals(entity.getListCode())) {
            repository.deleteByListCodeAndParentCode(PretReferentielInitializer.LIST_RULE_VALUE, entity.getCode());
            repository.flush();
        }
        if (PretReferentielInitializer.LIST_STRUCTURE_METIER.equals(entity.getListCode())) {
            syncStructurePrestations(entity.getCode(), List.of());
        }
        repository.delete(entity);
    }

    private void syncStructurePrestations(String structureCode, List<Long> selectedPrestationIds) {
        if (structureCode == null || structureCode.isBlank()) return;
        String targetCode = structureCode.trim().toUpperCase(Locale.ROOT);
        Set<Long> selectedSet = selectedPrestationIds == null
                ? Set.of()
                : selectedPrestationIds.stream().filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());

        List<PretPrestation> all = prestationRepository.findAll();
        List<PretPrestation> modified = new ArrayList<>();
        for (PretPrestation p : all) {
            boolean shouldBelong = selectedSet.contains(p.getId());
            boolean currentlyBelongs = p.getStructureCode() != null && targetCode.equalsIgnoreCase(p.getStructureCode().trim());
            if (shouldBelong && !currentlyBelongs) {
                p.setStructureCode(targetCode);
                modified.add(p);
            } else if (!shouldBelong && currentlyBelongs) {
                p.setStructureCode(null);
                modified.add(p);
            }
        }
        if (!modified.isEmpty()) {
            prestationRepository.saveAll(modified);
        }
    }

    private String generateNextCode(String listCode) {
        String prefix = switch (listCode) {
            case PretReferentielInitializer.LIST_RULE_TYPE -> "REGLE_PERSO_";
            case PretReferentielInitializer.LIST_CHARGE_TYPE -> "FRAIS_PERSO_";
            case PretReferentielInitializer.LIST_FRONT_STEP_TYPE -> "ETAPE_PERSO_";
            case PretReferentielInitializer.LIST_WORKFLOW_ROLE -> "ROLE_WF_";
            case PretReferentielInitializer.LIST_REJECTION_REASON -> "MOTIF_";
            case PretReferentielInitializer.LIST_STRUCTURE_METIER -> "STRUCT_";
            default -> "REF_";
        };
        List<PretReferentiel> existing = repository.findByListCodeOrderByDisplayOrderAscIdAsc(listCode);
        int max = 0;
        for (PretReferentiel e : existing) {
            if (e.getCode() != null && e.getCode().startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(e.getCode().substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + (max + 1);
    }

    private ReferentielItemResponse toItem(PretReferentiel e) {
        return new ReferentielItemResponse(
                e.getId(),
                e.getListCode(),
                e.getParentCode(),
                e.getCode(),
                e.getLabel(),
                e.getLabelAr(),
                e.getDisplayOrder(),
                e.isActive()
        );
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
