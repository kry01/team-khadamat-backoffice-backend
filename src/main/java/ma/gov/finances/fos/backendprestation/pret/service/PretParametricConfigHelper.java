package ma.gov.finances.fos.backendprestation.pret.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.*;
import ma.gov.finances.fos.backendprestation.pret.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Component
public class PretParametricConfigHelper {

    private final PretPrestationVersionRepository versions;
    private final PretPlageMontantRepository ranges;
    private final PretOptionRemboursementRepository repayments;
    private final PretChargePrestationRepository charges;
    private final PretParametrePrestationRepository parameters;
    private final PretRegleEligibiliteRepository rules;
    private final PretPieceJustificativeRepository documents;
    private final PretEtapeParcoursFrontRepository frontSteps;
    private final PretWorkflowEtapeRepository workflowSteps;
    private final ObjectMapper mapper;

    public PretParametricConfigHelper(
            PretPrestationVersionRepository versions,
            PretPlageMontantRepository ranges,
            PretOptionRemboursementRepository repayments,
            PretChargePrestationRepository charges,
            PretParametrePrestationRepository parameters,
            PretRegleEligibiliteRepository rules,
            PretPieceJustificativeRepository documents,
            PretEtapeParcoursFrontRepository frontSteps,
            PretWorkflowEtapeRepository workflowSteps,
            ObjectMapper mapper
    ) {
        this.versions = versions;
        this.ranges = ranges;
        this.repayments = repayments;
        this.charges = charges;
        this.parameters = parameters;
        this.rules = rules;
        this.documents = documents;
        this.frontSteps = frontSteps;
        this.workflowSteps = workflowSteps;
        this.mapper = mapper;
    }

    public ParametricConfigDto defaultTemplateConfig(String label, String description) {
        return new ParametricConfigDto(
                label != null ? label : "",
                null,
                null,
                null,
                null,
                null,
                description,
                null,
                "0",
                null,
                true,
                List.of("ENVOYE"),
                List.of(),
                List.of(
                        new RangeItem(null, "Formule standard", null, null, null, "10000", "50000", "5000", 3, 1, null, "PRET", "ALL", "RANGE", null, null, null, null, null)
                ),
                List.of(
                        new RepaymentItem(null, "ACTIVE", "PRIME", 1, 18, "BIMONTHLY", null, null, null),
                        new RepaymentItem(null, "RETIRED", "PENSION", 1, 36, "MONTHLY", null, null, null)
                ),
                List.of(),
                List.of(),
                List.of(
                        new RuleItem(null, "STATUT_REGULIER", "MEMBER_STATUS_REGULAR", "Situation administrative régulière", null, "ALL", "EQ", "ACTIVE", "BLOQUANT", "Votre situation administrative doit être régulière.", null, 1, true),
                        new RuleItem(null, "RIB_OBLIGATOIRE", "VERIFIED_RIB_REQUIRED", "RIB adhérent renseigné", null, "ALL", "EXISTS", "true", "BLOQUANT", "Veuillez renseigner votre RIB avant de soumettre.", null, 2, true),
                        new RuleItem(null, "QC_MIN", "QUOTITE_MIN_REMAINING", "Quotité cessible minimale après échéance", null, "ALL", "GT", "1500", "BLOQUANT", "La quotité cessible restante doit dépasser 1 500 DH.", null, 3, true)
                ),
                List.of(),
                List.of(
                        new WizardStepItem(null, "AMOUNT_DURATION", "AMOUNT_DURATION", "Montant & Durée", null, "Sélectionnez le montant souhaité et la durée de remboursement.", null, null, null, true, 1, "ALL", true),
                        new WizardStepItem(null, "RIB_VALIDATION", "RIB_VALIDATION", "Confirmation du RIB", null, "Vérifiez votre RIB pour le virement.", null, null, null, true, 2, "ALL", true),
                        new WizardStepItem(null, "CONTACT_VALIDATION", "CONTACT_VALIDATION", "Coordonnées personnelles", null, "Vérifiez votre e-mail, téléphone et adresse.", null, null, null, true, 3, "ALL", true),
                        new WizardStepItem(null, "SUMMARY_AMORTIZATION", "SUMMARY_AMORTIZATION", "Récapitulatif & Échéances", null, "Vérifiez le détail de votre demande avant confirmation.", null, null, null, true, 4, "ALL", true),
                        new WizardStepItem(null, "CONSENT_DEDUCTION", "CONSENT_DEDUCTION", "Autorisation de prélèvement", null, null, null, "J’autorise la Fondation à procéder aux prélèvements des échéances de cette prestation.", null, true, 5, "ALL", true)
                ),
                List.of(
                        new WorkflowStepItem(null, "ENVOYE", "Envoyé", "Demande envoyée", null, "Votre demande a bien été transmise.", null, 1, "CASE_MANAGER", "WAIT", 5, "ALL", "neutral", true, false, List.of(
                                new TransitionItem("VALIDER_METIER", "Valider (Métier)", "VALIDE_METIER", "business:approve", false, false),
                                new TransitionItem("REJETER", "Rejeter le dossier", "REJETE", "business:approve", true, true)
                        )),
                        new WorkflowStepItem(null, "VALIDE_METIER", "Validé métier", "Dossier validé par le métier", null, "Votre dossier a été validé par le service métier.", null, 2, "DAF_VALIDATOR", "WAIT", 5, "ALL", "neutral", false, false, List.of(
                                new TransitionItem("VISER_DAF", "Accorder le visa DAF", "VISE_DAF", "finance:approve", false, false),
                                new TransitionItem("RETOUR_METIER", "Retourner au métier", "ENVOYE", "finance:return", false, true)
                        )),
                        new WorkflowStepItem(null, "VISE_DAF", "Visé DAF", "Validé par la DAF", null, "Ordre de virement en cours de préparation.", null, 3, "DAF_VALIDATOR", "WAIT", 3, "ALL", "success", false, false, List.of(
                                new TransitionItem("GENERER_OV", "Générer l’ordre de virement", "VIRE", "transfers:write", false, false)
                        )),
                        new WorkflowStepItem(null, "VIRE", "Viré", "Virement effectué", null, "Le montant a été viré sur votre compte.", null, 4, "DAF_VALIDATOR", "NONE", null, "ALL", "success", false, true, List.of()),
                        new WorkflowStepItem(null, "REJETE", "Rejeté", "Demande refusée", null, "Votre demande n’a pas pu être acceptée.", null, 5, "CASE_MANAGER", "NONE", null, "ALL", "danger", false, true, List.of())
                ),
                "PRET",
                null,
                null,
                null,
                null,
                null,
                "MANUAL",
                true,
                "BUDGET",
                null,
                null,
                0,
                "NONE"
        );
    }

    public ParametricConfigDto readTemplateConfig(String json, String fallbackLabel, String fallbackDesc) {
        if (json == null || json.isBlank()) {
            return defaultTemplateConfig(fallbackLabel, fallbackDesc);
        }
        try {
            ParametricConfigDto parsed = mapper.readValue(json, ParametricConfigDto.class);
            return normalizeConfig(parsed);
        } catch (Exception e) {
            return defaultTemplateConfig(fallbackLabel, fallbackDesc);
        }
    }

    public String writeTemplateConfig(ParametricConfigDto cfg) {
        ParametricConfigDto normalized = normalizeConfig(cfg);
        validateRangeBudgets(normalized);
        validateRepaymentCeilings(normalized.nature(), normalized.amountRanges(), normalized.repaymentOptions());
        validateFrontSteps(normalized.nature(), normalized.frontSteps());
        validateWorkflowTransitions(normalized.workflowSteps());
        try {
            return mapper.writeValueAsString(normalized);
        } catch (Exception e) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_CONFIG_JSON", "Configuration paramétrique invalide.");
        }
    }

    /** Vérifie que le montant max (ou fixe) d'aucune formule ne dépasse le budget alloué applicable. */
    private void validateRangeBudgets(ParametricConfigDto cfg) {
        if (cfg.amountRanges() == null || cfg.amountRanges().isEmpty()) return;
        String nature = defaultUpper(cfg.nature(), "PRET");
        boolean shared = cfg.sharedQuota() == null || cfg.sharedQuota();
        String quotaMode = defaultUpper(cfg.quotaMode(), "BUDGET");
        BigDecimal globalBudget = optDecimal(cfg.budget(), 2);
        BigDecimal budgetPret = optDecimal(cfg.budgetPret(), 2);
        BigDecimal budgetDon = optDecimal(cfg.budgetDon(), 2);

        int idx = 1;
        for (RangeItem item : cfg.amountRanges()) {
            String calcMode = defaultUpper(item.calculationMode(), "RANGE");
            if ("PERCENTAGE".equals(calcMode)) {
                idx++;
                continue;
            }
            String benefitKind = "DON".equals(nature) ? "DON"
                    : ("PRET".equals(nature) ? "PRET" : defaultUpper(item.benefitKind(), "PRET"));

            BigDecimal effBudget = null;
            if (!shared) {
                BigDecimal dedicated = optDecimal(item.allocatedBudget(), 2);
                if (dedicated != null && dedicated.signum() > 0) effBudget = dedicated;
            } else if (!"PLACES".equals(quotaMode)) {
                if ("PRET_DON".equals(nature)) {
                    BigDecimal part = "DON".equals(benefitKind) ? budgetDon : budgetPret;
                    effBudget = (part != null && part.signum() > 0) ? part : globalBudget;
                } else {
                    effBudget = globalBudget;
                }
            }

            if (effBudget != null && effBudget.signum() > 0) {
                BigDecimal min = decimalOrZero(item.minAmount(), 2);
                BigDecimal max = "FIXED".equals(calcMode) ? min : decimalOrZero(item.maxAmount(), 2);
                String ref = item.label() != null && !item.label().isBlank() ? item.label().trim() : "Formule #" + idx;
                if (max.compareTo(effBudget) > 0) {
                    throw new PretApiException(
                            HttpStatus.BAD_REQUEST,
                            "AMOUNT_EXCEEDS_BUDGET",
                            ref + " : le montant maximal (" + max.toPlainString()
                                    + " DH) ne peut pas dépasser le budget alloué (" + effBudget.toPlainString() + " DH)."
                    );
                }
            }
            if ("RANGE".equals(calcMode)) {
                BigDecimal min = decimalOrZero(item.minAmount(), 2);
                BigDecimal max = decimalOrZero(item.maxAmount(), 2);
                BigDecimal step = decimalOrZero(item.stepAmount(), 2);
                BigDecimal spread = max.subtract(min);
                String ref = item.label() != null && !item.label().isBlank() ? item.label().trim() : "Formule #" + idx;
                if (step.signum() > 0 && spread.signum() > 0) {
                    if (step.compareTo(spread) > 0) {
                        throw new PretApiException(
                                HttpStatus.BAD_REQUEST,
                                "INVALID_STEP_AMOUNT",
                                ref + " : le palier (" + step.toPlainString()
                                        + " DH) ne peut pas dépasser l’écart entre montant max et min (" + spread.toPlainString() + " DH)."
                        );
                    }
                    if (spread.remainder(step).signum() != 0) {
                        throw new PretApiException(
                                HttpStatus.BAD_REQUEST,
                                "INVALID_STEP_AMOUNT",
                                ref + " : le palier (" + step.toPlainString()
                                        + " DH) doit diviser exactement l’écart entre min et max (" + spread.toPlainString() + " DH)."
                        );
                    }
                }
            }
            idx++;
        }
    }

    /** Vérifie qu'aucune option de remboursement ne dépasse le plafond d'échéances issu de la durée maximale. */
    private void validateRepaymentCeilings(String nature, List<RangeItem> rangeItems, List<RepaymentItem> repItems) {
        if ("DON".equalsIgnoreCase(defaultUpper(nature, "PRET")) || repItems == null || rangeItems == null) return;
        for (RepaymentItem item : repItems) {
            if (item.maxInstalments() == null) continue;
            String freq = defaultUpper(item.frequency(), "");
            String mode = defaultUpper(item.mode(), "PRIME");
            boolean isMonthly = "MONTHLY".equals(freq)
                    || (!"BIMONTHLY".equals(freq) && ("SALAIRE".equals(mode) || "PENSION".equals(mode)));

            Integer ceiling = null;
            if (item.rangeIndex() != null && item.rangeIndex() >= 0 && item.rangeIndex() < rangeItems.size()) {
                RangeItem lr = rangeItems.get(item.rangeIndex());
                ceiling = computeCeilingForRange(lr, isMonthly);
            } else {
                String pop = defaultUpper(item.beneficiaryType(), "ALL");
                List<RangeItem> pretRanges = rangeItems.stream()
                        .filter(r -> !"DON".equalsIgnoreCase(defaultUpper(r.benefitKind(), "PRET")))
                        .filter(r -> (r.maxYears() != null && r.maxYears() > 0) || (r.maxMonths() != null && r.maxMonths() > 0))
                        .toList();
                List<RangeItem> exact = pretRanges.stream()
                        .filter(r -> pop.equalsIgnoreCase(defaultUpper(r.beneficiaryType(), "ALL"))).toList();
                List<RangeItem> globals = pretRanges.stream()
                        .filter(r -> "ALL".equalsIgnoreCase(defaultUpper(r.beneficiaryType(), "ALL"))).toList();
                List<RangeItem> pool = !exact.isEmpty() ? exact : (!globals.isEmpty() ? globals : pretRanges);
                int best = 0;
                for (RangeItem r : pool) {
                    Integer c = computeCeilingForRange(r, isMonthly);
                    if (c != null && c > best) best = c;
                }
                if (best > 0) ceiling = best;
            }
            if (ceiling != null && item.maxInstalments() > ceiling) {
                throw new PretApiException(
                        HttpStatus.BAD_REQUEST,
                        "INVALID_REPAYMENT_INSTALMENTS",
                        "Le nombre maximal d’échéances (" + item.maxInstalments() + ") pour " + mode
                                + " ne peut pas dépasser le plafond issu de la durée maximale (" + ceiling + " échéances)."
                );
            }
        }
    }

    private Integer computeCeilingForRange(RangeItem r, boolean isMonthly) {
        if (r == null || "DON".equalsIgnoreCase(defaultUpper(r.benefitKind(), "PRET"))) return null;
        if (r.maxYears() != null && r.maxYears() > 0) {
            return isMonthly ? r.maxYears() * 12 : r.maxYears() * 6;
        }
        if (r.maxMonths() != null && r.maxMonths() > 0) {
            return isMonthly ? r.maxMonths() : Math.max(1, r.maxMonths() / 2);
        }
        return null;
    }

    /** Pour toute prestation de nature PRET ou PRET_DON, l'étape Autorisation de prélèvement est obligatoire. */
    private void validateFrontSteps(String nature, List<WizardStepItem> steps) {
        String nat = defaultUpper(nature, "PRET");
        if ("DON".equals(nat)) return;
        boolean hasDeduction = steps != null && steps.stream().anyMatch(s ->
                s.active()
                        && s.mandatory()
                        && "CONSENT_DEDUCTION".equalsIgnoreCase(s.stepType())
        );
        if (!hasDeduction) {
            throw new PretApiException(
                    HttpStatus.BAD_REQUEST,
                    "CONSENT_DEDUCTION_REQUIRED",
                    "Pour un prêt, l’étape obligatoire « Autorisation de prélèvement » ne peut pas être supprimée ni désactivée."
            );
        }
    }

    /** Vérifie que chaque décision (transition) du workflow pointe vers un statut d'arrivée existant. */
    private void validateWorkflowTransitions(List<WorkflowStepItem> steps) {
        if (steps == null || steps.isEmpty()) return;
        Set<String> validCodes = new HashSet<>();
        int idx = 1;
        for (WorkflowStepItem step : steps) {
            validCodes.add(defaultUpper(step.code(), "ETAPE_" + idx));
            idx++;
        }
        idx = 1;
        for (WorkflowStepItem step : steps) {
            String stepLabel = step.backofficeLabel() != null && !step.backofficeLabel().isBlank()
                    ? step.backofficeLabel().trim()
                    : defaultUpper(step.code(), "ETAPE_" + idx);
            if (step.transitions() != null) {
                for (TransitionItem tr : step.transitions()) {
                    String target = tr.targetStateCode() != null ? tr.targetStateCode().trim().toUpperCase(Locale.ROOT) : "";
                    if (target.isEmpty() || !validCodes.contains(target)) {
                        String actionName = tr.actionLabel() != null && !tr.actionLabel().isBlank()
                                ? tr.actionLabel().trim()
                                : (tr.actionCode() != null ? tr.actionCode().trim() : "Décision");
                        throw new PretApiException(
                                HttpStatus.BAD_REQUEST,
                                "INVALID_WORKFLOW_TARGET_STATE",
                                "L’étape « " + stepLabel + " » contient une décision « " + actionName
                                        + " » qui mène vers un statut d’arrivée inexistant (" + (target.isEmpty() ? "vide" : target) + ")."
                        );
                    }
                }
            }
            idx++;
        }
    }

    public ParametricConfigDto normalizeConfig(ParametricConfigDto c) {
        if (c == null) return defaultTemplateConfig("", null);
        return new ParametricConfigDto(
                c.campaignTitle() != null ? c.campaignTitle() : "",
                c.campaignTitleAr(),
                c.startDate(),
                cleanTime(c.startTime()),
                c.endDate(),
                cleanTime(c.endTime()),
                c.description(),
                c.descriptionAr(),
                c.annualRate() != null && !c.annualRate().isBlank() ? c.annualRate() : "0",
                c.budget() != null && !c.budget().isBlank() ? c.budget() : null,
                c.allowWithdrawal(),
                c.withdrawalStatuses() != null && !c.withdrawalStatuses().isEmpty() ? c.withdrawalStatuses() : List.of("ENVOYE"),
                c.advantages() != null ? c.advantages() : List.of(),
                c.amountRanges() != null ? c.amountRanges() : List.of(),
                c.repaymentOptions() != null ? c.repaymentOptions() : List.of(),
                c.charges() != null ? c.charges() : List.of(),
                c.customParameters() != null ? c.customParameters() : List.of(),
                c.eligibilityRules() != null ? c.eligibilityRules() : List.of(),
                c.requiredDocuments() != null ? c.requiredDocuments() : List.of(),
                c.frontSteps() != null ? c.frontSteps() : List.of(),
                c.workflowSteps() != null ? c.workflowSteps() : List.of(),
                defaultUpper(c.nature(), "PRET"),
                c.maxPlaces(),
                c.budgetPret() != null && !c.budgetPret().isBlank() ? c.budgetPret() : null,
                c.budgetDon() != null && !c.budgetDon().isBlank() ? c.budgetDon() : null,
                c.placesPret(),
                c.placesDon(),
                defaultUpper(c.processingMode(), "MANUAL"),
                c.sharedQuota() != null ? c.sharedQuota() : true,
                defaultUpper(c.quotaMode(), "BUDGET"),
                c.previousBudget() != null && !c.previousBudget().isBlank() ? c.previousBudget() : null,
                c.budgetAugmentation() != null && !c.budgetAugmentation().isBlank() ? c.budgetAugmentation() : null,
                c.primeFirstDueShift() != null && c.primeFirstDueShift() > 0 ? c.primeFirstDueShift() : 0,
                defaultUpper(c.notaryRibPhase(), "NONE"),
                c.budgetAugmentations() != null ? c.budgetAugmentations() : List.of(),
                c.placesAugmentations() != null ? c.placesAugmentations() : List.of()
        );
    }

    /** Deep-writes a ParametricConfigDto onto a PretPrestationVersion and all 8 normalized child tables. */
    public void applyConfigToVersion(PretPrestationVersion pv, ParametricConfigDto rawCfg, boolean preserveCampaignTitle) {
        ParametricConfigDto cfg = normalizeConfig(rawCfg);
        Long versionId = pv.getId();

        if (!preserveCampaignTitle && cfg.campaignTitle() != null && !cfg.campaignTitle().isBlank()) {
            pv.setCampaignTitle(cfg.campaignTitle().trim());
        }
        if (!preserveCampaignTitle) {
            pv.setCampaignTitleAr(clean(cfg.campaignTitleAr()));
        }
        if (cfg.startTime() != null && cfg.startDate() == null) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE",
                    "Veuillez renseigner la date d’ouverture pour pouvoir définir une heure d’ouverture.");
        }
        if (cfg.endTime() != null && cfg.endDate() == null) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE",
                    "Veuillez renseigner la date de clôture pour pouvoir définir une heure de clôture.");
        }
        if (cfg.startDate() != null && cfg.endDate() != null) {
            if (cfg.endDate().isBefore(cfg.startDate())) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE",
                        "La date de clôture doit être postérieure ou égale à la date d’ouverture.");
            }
            if (cfg.endDate().isEqual(cfg.startDate())) {
                String effStart = cfg.startTime() != null ? cfg.startTime() : "00:00";
                String effEnd = cfg.endTime() != null ? cfg.endTime() : "23:59";
                if (effEnd.compareTo(effStart) <= 0) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_TIME_RANGE",
                            "L’heure de clôture doit être strictement postérieure à l’heure d’ouverture.");
                }
            }
        }
        pv.setStartDate(cfg.startDate());
        pv.setStartTime(cfg.startTime());
        pv.setEndDate(cfg.endDate());
        pv.setEndTime(cfg.endTime());
        pv.setDescription(clean(cfg.description()));
        pv.setDescriptionAr(clean(cfg.descriptionAr()));
        String nature = defaultUpper(cfg.nature(), "PRET");
        pv.setNature(nature);
        pv.setAnnualRate("DON".equals(nature) ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP) : decimalOrZero(cfg.annualRate(), 4));
        pv.setBudget(optDecimal(cfg.budget(), 2));
        pv.setMaxPlaces(cfg.maxPlaces());
        pv.setBudgetPret(optDecimal(cfg.budgetPret(), 2));
        pv.setBudgetDon(optDecimal(cfg.budgetDon(), 2));
        pv.setPlacesPret(cfg.placesPret());
        pv.setPlacesDon(cfg.placesDon());
        String procMode = defaultUpper(cfg.processingMode(), "MANUAL");
        pv.setProcessingMode(procMode);
        pv.setPrimeFirstDueShift("AUTOMATIC".equals(procMode)
                ? 0
                : (cfg.primeFirstDueShift() != null && cfg.primeFirstDueShift() > 0 ? cfg.primeFirstDueShift() : 0));
        pv.setNotaryRibPhase(defaultUpper(cfg.notaryRibPhase(), "NONE"));
        pv.setSharedQuota(cfg.sharedQuota() != null ? cfg.sharedQuota() : true);
        pv.setQuotaMode(defaultUpper(cfg.quotaMode(), "BUDGET"));
        pv.setPreviousBudget(optDecimal(cfg.previousBudget(), 2));
        pv.setBudgetAugmentation(optDecimal(cfg.budgetAugmentation(), 2));
        pv.setBudgetAugmentationsJson(writeJsonSafe(cfg.budgetAugmentations() != null ? cfg.budgetAugmentations() : List.of()));
        pv.setPlacesAugmentationsJson(writeJsonSafe(cfg.placesAugmentations() != null ? cfg.placesAugmentations() : List.of()));
        pv.setAllowWithdrawal(cfg.allowWithdrawal());
        String wsStr = cfg.withdrawalStatuses().stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .reduce((a, b) -> a + "," + b)
                .orElse("ENVOYE");
        pv.setWithdrawalStatuses(wsStr);
        pv.setAdvantagesJson(writeJsonSafe(cfg.advantages()));
        pv.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        versions.saveAndFlush(pv);

        // 1. Amount Ranges & 2. Repayment Options
        // Supprimer pret_option_remboursement AVANT pret_plage_montant (FK fk_pret_option_remb_plage)
        validateRangeBudgets(cfg);
        validateRepaymentCeilings(nature, cfg.amountRanges(), cfg.repaymentOptions());
        repayments.deleteByVersionId(versionId);
        repayments.flush();
        ranges.deleteByVersionId(versionId);
        ranges.flush();
        List<Long> savedRangeIdsByIndex = new ArrayList<>();
        Map<Long, Long> oldToNewRangeId = new HashMap<>();
        int idx = 1;
        for (RangeItem item : cfg.amountRanges()) {
            String calcMode = defaultUpper(item.calculationMode(), "RANGE");
            String benefitKind = "DON".equals(nature) ? "DON" : ("PRET".equals(nature) ? "PRET" : defaultUpper(item.benefitKind(), "PRET"));
            BigDecimal min = decimalOrZero(item.minAmount(), 2);
            BigDecimal max = "FIXED".equals(calcMode) ? min : decimalOrZero(item.maxAmount(), 2);
            BigDecimal step = "RANGE".equals(calcMode) ? decimalOrZero(item.stepAmount(), 2) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            BigDecimal pct = optDecimal(item.percentageRate(), 4);

            if ("PERCENTAGE".equals(calcMode)) {
                if (pct == null || pct.signum() <= 0 || pct.compareTo(new BigDecimal("100")) > 0) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_AMOUNT_RANGE",
                            "Pourcentage invalide : il doit être compris entre 0 et 100 %.");
                }
            } else if ("FIXED".equals(calcMode)) {
                if (min.signum() <= 0) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_AMOUNT_RANGE",
                            "Montant fixe invalide : le montant doit être supérieur à 0 DH.");
                }
            } else {
                if (min.signum() < 0 || max.compareTo(min) < 0 || step.signum() <= 0) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_AMOUNT_RANGE",
                            "Plage de montant invalide : vérifiez que Montant Max >= Montant Min et Palier > 0.");
                }
            }

            PretPlageMontant r = new PretPlageMontant();
            r.setVersionId(versionId);
            r.setLabel(clean(item.label()));
            r.setLabelAr(clean(item.labelAr()));
            r.setMinGrade(item.minGrade());
            r.setMaxGrade(item.maxGrade());
            r.setMinAmount(min);
            r.setMaxAmount(max);
            r.setStepAmount(step);
            r.setMaxYears("DON".equals(benefitKind) ? null : item.maxYears());
            r.setMaxMonths("DON".equals(benefitKind) ? null : item.maxMonths());
            r.setBenefitKind(benefitKind);
            r.setBeneficiaryType(defaultUpper(item.beneficiaryType(), "ALL"));
            r.setCalculationMode(calcMode);
            r.setPercentageRate("PERCENTAGE".equals(calcMode) ? pct : null);
            r.setAllocatedPlaces(item.allocatedPlaces());
            r.setAllocatedBudget(optDecimal(item.allocatedBudget(), 2));
            r.setPreviousAllocatedBudget(optDecimal(item.previousAllocatedBudget(), 2));
            r.setAllocatedBudgetAugmentation(optDecimal(item.allocatedBudgetAugmentation(), 2));
            r.setAllocatedBudgetAugmentationsJson(writeJsonSafe(
                    item.allocatedBudgetAugmentations() != null ? item.allocatedBudgetAugmentations() : List.of()));
            r.setAllocatedPlacesAugmentationsJson(writeJsonSafe(
                    item.allocatedPlacesAugmentations() != null ? item.allocatedPlacesAugmentations() : List.of()));
            r.setDisplayOrder(item.displayOrder() != null ? item.displayOrder() : idx);
            PretPlageMontant savedRange = ranges.saveAndFlush(r);
            savedRangeIdsByIndex.add(savedRange.getId());
            if (item.id() != null) {
                oldToNewRangeId.put(item.id(), savedRange.getId());
            }
            idx++;
        }

        // 2. Repayment Options (déjà purgées avant pret_plage_montant)
        for (RepaymentItem item : cfg.repaymentOptions()) {
            PretOptionRemboursement o = new PretOptionRemboursement();
            o.setVersionId(versionId);
            o.setBeneficiaryType(defaultUpper(item.beneficiaryType(), "ALL"));
            o.setMode(defaultUpper(item.mode(), "PRIME"));
            int minInst = Math.max(1, item.minInstalments() == null ? 1 : item.minInstalments());
            int maxInst = Math.max(minInst, item.maxInstalments() == null ? 18 : item.maxInstalments());
            o.setMinInstalments(minInst);
            o.setMaxInstalments(maxInst);
            o.setFrequency(defaultUpper(item.frequency(), "BIMONTHLY"));
            o.setMinGrade(item.minGrade());
            o.setMaxGrade(item.maxGrade());
            o.setAmountCap(optDecimal(item.amountCap(), 2));
            Long resolvedRangeId = null;
            if (item.rangeIndex() != null && item.rangeIndex() >= 0 && item.rangeIndex() < savedRangeIdsByIndex.size()) {
                resolvedRangeId = savedRangeIdsByIndex.get(item.rangeIndex());
            } else if (item.rangeId() != null) {
                resolvedRangeId = oldToNewRangeId.get(item.rangeId());
            }
            o.setRangeId(resolvedRangeId);
            repayments.save(o);
        }

        // 3. Charges
        charges.deleteByVersionId(versionId);
        charges.flush();
        idx = 1;
        for (ChargeItem item : cfg.charges()) {
            PretChargePrestation c = new PretChargePrestation();
            c.setVersionId(versionId);
            c.setCode(defaultUpper(item.code(), "CHARGE_" + idx));
            c.setChargeType(defaultUpper(item.chargeType(), "FRAIS_DOSSIER"));
            c.setRatePercent(optDecimal(item.ratePercent(), 4));
            c.setFixedAmount(optDecimal(item.fixedAmount(), 2));
            c.setMinCapital(optDecimal(item.minCapital(), 2));
            c.setMaxCapital(optDecimal(item.maxCapital(), 2));
            c.setBeneficiaryType(defaultUpper(item.beneficiaryType(), "ALL"));
            c.setDescription(clean(item.description()));
            c.setDescriptionAr(clean(item.descriptionAr()));
            c.setToConfirm(item.toConfirm());
            String condField = clean(item.conditionField());
            if (condField == null || "NONE".equalsIgnoreCase(condField)) {
                c.setConditionField(null);
                c.setConditionOperator(null);
                c.setConditionValue(null);
                c.setConditionValueMax(null);
            } else {
                c.setConditionField(condField.toUpperCase(Locale.ROOT));
                c.setConditionOperator(defaultUpper(item.conditionOperator(), "GTE"));
                c.setConditionValue(clean(item.conditionValue()));
                c.setConditionValueMax("BETWEEN".equalsIgnoreCase(c.getConditionOperator())
                        ? clean(item.conditionValueMax())
                        : null);
            }
            charges.save(c);
            idx++;
        }

        // 4. Custom Parameters
        parameters.deleteByVersionId(versionId);
        parameters.flush();
        idx = 1;
        for (CustomParamItem item : cfg.customParameters()) {
            PretParametrePrestation p = new PretParametrePrestation();
            p.setVersionId(versionId);
            String code = item.code() == null || item.code().isBlank()
                    ? "PARAM_" + idx
                    : item.code().trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
            p.setCode(code);
            p.setLabel(item.label() == null || item.label().isBlank() ? code : item.label().trim());
            p.setLabelAr(clean(item.labelAr()));
            p.setCategory(defaultUpper(item.category(), "INFO"));
            p.setValueType(defaultUpper(item.valueType(), "TEXT"));
            p.setDefaultValue(clean(item.defaultValue()));
            p.setUnit(clean(item.unit()));
            p.setOptionsJson(item.options() == null || item.options().isEmpty() ? null : writeJsonSafe(item.options()));
            p.setRequired(item.required());
            p.setHelpText(clean(item.helpText()));
            p.setHelpTextAr(clean(item.helpTextAr()));
            p.setStepCode(clean(item.stepCode()));
            p.setVisibleFront(item.visibleFront());
            p.setDisplayOrder(item.displayOrder() != null ? item.displayOrder() : idx);
            p.setActive(item.active());
            parameters.save(p);
            idx++;
        }

        // 5. Eligibility Rules
        rules.deleteByVersionId(versionId);
        rules.flush();
        idx = 1;
        for (RuleItem item : cfg.eligibilityRules()) {
            PretRegleEligibilite r = new PretRegleEligibilite();
            r.setVersionId(versionId);
            String code = defaultUpper(item.code(), "RULE_" + idx);
            r.setCode(code);
            r.setRuleType(defaultUpper(item.ruleType(), "MEMBER_STATUS_REGULAR"));
            r.setAdherentField(clean(item.adherentField()));
            r.setLabel(item.label() == null || item.label().isBlank() ? code : item.label().trim());
            r.setLabelAr(clean(item.labelAr()));
            r.setTargetPopulation(defaultUpper(item.targetPopulation(), "ALL"));
            r.setOperator(defaultUpper(item.operator(), "GTE"));
            r.setReferenceValue(clean(item.referenceValue()));
            r.setEffect(defaultUpper(item.effect(), "BLOQUANT"));
            r.setFailureMessage(clean(item.failureMessage()));
            r.setFailureMessageAr(clean(item.failureMessageAr()));
            r.setDisplayOrder(item.displayOrder() != null ? item.displayOrder() : idx);
            r.setActive(item.active());
            rules.save(r);
            idx++;
        }

        // 6. Required Documents
        documents.deleteByVersionId(versionId);
        documents.flush();
        idx = 1;
        for (DocumentItem item : cfg.requiredDocuments()) {
            PretPieceJustificative d = new PretPieceJustificative();
            d.setVersionId(versionId);
            String code = defaultUpper(item.code(), "DOC_" + idx);
            d.setCode(code);
            d.setLabel(item.label() == null || item.label().isBlank() ? code : item.label().trim());
            d.setLabelAr(clean(item.labelAr()));
            d.setDescription(clean(item.description()));
            d.setDescriptionAr(clean(item.descriptionAr()));
            d.setMandatory(item.mandatory());
            d.setDocumentPhase(defaultUpper(item.documentPhase(), "PHASE_1"));
            d.setExtensions(item.extensions() == null || item.extensions().isBlank() ? "pdf" : item.extensions().trim().toLowerCase(Locale.ROOT));
            d.setMaxSizeBytes(item.maxSizeBytes() == null || item.maxSizeBytes() <= 0 ? 10485760L : item.maxSizeBytes());
            d.setCondition(defaultUpper(item.condition(), "ALL"));
            d.setDisplayOrder(item.displayOrder() != null ? item.displayOrder() : idx);
            documents.save(d);
            idx++;
        }

        // 7. Front Wizard Steps
        validateFrontSteps(nature, cfg.frontSteps());
        frontSteps.deleteByVersionId(versionId);
        frontSteps.flush();
        idx = 1;
        for (WizardStepItem item : cfg.frontSteps()) {
            PretEtapeParcoursFront s = new PretEtapeParcoursFront();
            s.setVersionId(versionId);
            String code = defaultUpper(item.code(), "STEP_" + idx);
            s.setCode(code);
            s.setStepType(defaultUpper(item.stepType(), "CONTACT_VALIDATION"));
            s.setLabel(item.label() == null || item.label().isBlank() ? code : item.label().trim());
            s.setLabelAr(clean(item.labelAr()));
            s.setDescription(clean(item.description()));
            s.setDescriptionAr(clean(item.descriptionAr()));
            s.setConsentText(clean(item.consentText()));
            s.setConsentTextAr(clean(item.consentTextAr()));
            s.setMandatory(item.mandatory());
            s.setStepOrder(item.stepOrder() != null ? item.stepOrder() : idx);
            s.setCondition(defaultUpper(item.condition(), "ALL"));
            s.setActive(item.active());
            frontSteps.save(s);
            idx++;
        }

        // 8. Unified Workflow Steps
        validateWorkflowTransitions(cfg.workflowSteps());
        workflowSteps.deleteByVersionId(versionId);
        workflowSteps.flush();
        idx = 1;
        for (WorkflowStepItem item : cfg.workflowSteps()) {
            PretWorkflowEtape ws = new PretWorkflowEtape();
            ws.setVersionId(versionId);
            String code = defaultUpper(item.code(), "ETAPE_" + idx);
            ws.setCode(code);
            String boLabel = item.backofficeLabel() == null || item.backofficeLabel().isBlank() ? code : item.backofficeLabel().trim();
            ws.setBackofficeLabel(boLabel);
            ws.setFrontofficeLabel(item.frontofficeLabel() == null || item.frontofficeLabel().isBlank() ? boLabel : item.frontofficeLabel().trim());
            ws.setFrontofficeLabelAr(clean(item.frontofficeLabelAr()));
            ws.setFrontDescription(clean(item.frontDescription()));
            ws.setFrontDescriptionAr(clean(item.frontDescriptionAr()));
            ws.setStepOrder(item.stepOrder() != null ? item.stepOrder() : idx);
            ws.setResponsibleRole(item.responsibleRole() == null || item.responsibleRole().isBlank() ? "CASE_MANAGER" : item.responsibleRole().trim());
            ws.setExpectedMemberAction(defaultUpper(item.expectedMemberAction(), "WAIT"));
            ws.setSlaDays(item.slaDays());
            ws.setCondition(defaultUpper(item.condition(), "ALL"));
            ws.setBadgeKind(item.badgeKind() == null || item.badgeKind().isBlank() ? "neutral" : item.badgeKind().trim());
            ws.setInitialState(item.initialState());
            ws.setFinalState(item.finalState());
            ws.setTransitionsJson(writeJsonSafe(item.transitions() == null ? List.of() : item.transitions()));
            workflowSteps.save(ws);
            idx++;
        }
    }

    public ParametricConfigDto readConfigFromVersion(PretPrestationVersion pv) {
        Long versionId = pv.getId();
        List<AdvantageItem> advs = readJsonList(pv.getAdvantagesJson(), new TypeReference<>() {});
        List<String> wStatuses = pv.getWithdrawalStatuses() == null || pv.getWithdrawalStatuses().isBlank()
                ? List.of("ENVOYE")
                : Arrays.stream(pv.getWithdrawalStatuses().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();

        List<RangeItem> rangeItems = ranges.findByVersionIdOrderByDisplayOrderAscIdAsc(versionId).stream()
                .map(r -> new RangeItem(
                        r.getId(), r.getLabel(), r.getLabelAr(), r.getMinGrade(), r.getMaxGrade(),
                        str(r.getMinAmount()), str(r.getMaxAmount()), str(r.getStepAmount()),
                        r.getMaxYears(), r.getDisplayOrder(),
                        r.getMaxMonths(),
                        defaultUpper(r.getBenefitKind(), "PRET"),
                        defaultUpper(r.getBeneficiaryType(), "ALL"),
                        defaultUpper(r.getCalculationMode(), "RANGE"),
                        str(r.getPercentageRate()),
                        r.getAllocatedPlaces(),
                        str(r.getAllocatedBudget()),
                        str(r.getPreviousAllocatedBudget()),
                        str(r.getAllocatedBudgetAugmentation()),
                        readJsonList(r.getAllocatedBudgetAugmentationsJson(), new TypeReference<>() {}),
                        readJsonList(r.getAllocatedPlacesAugmentationsJson(), new TypeReference<>() {})
                )).toList();

        Map<Long, Integer> rangeIndexById = new HashMap<>();
        for (int i = 0; i < rangeItems.size(); i++) {
            if (rangeItems.get(i).id() != null) {
                rangeIndexById.put(rangeItems.get(i).id(), i);
            }
        }
        List<RepaymentItem> repItems = repayments.findByVersionIdOrderByIdAsc(versionId).stream()
                .map(o -> new RepaymentItem(
                        o.getId(), o.getBeneficiaryType(), o.getMode(), o.getMinInstalments(),
                        o.getMaxInstalments(), o.getFrequency(), o.getMinGrade(), o.getMaxGrade(),
                        str(o.getAmountCap()), o.getRangeId(),
                        o.getRangeId() != null ? rangeIndexById.get(o.getRangeId()) : null
                )).toList();

        List<ChargeItem> chargeItems = charges.findByVersionIdOrderByIdAsc(versionId).stream()
                .map(c -> new ChargeItem(
                        c.getId(), c.getCode(), c.getChargeType(), str(c.getRatePercent()),
                        str(c.getFixedAmount()), str(c.getMinCapital()), str(c.getMaxCapital()),
                        c.getBeneficiaryType(), c.getDescription(), c.getDescriptionAr(), c.isToConfirm(),
                        c.getConditionField(), c.getConditionOperator(), c.getConditionValue(), c.getConditionValueMax()
                )).toList();

        List<CustomParamItem> paramItems = parameters.findByVersionIdOrderByDisplayOrderAscIdAsc(versionId).stream()
                .map(p -> new CustomParamItem(
                        p.getId(), p.getCode(), p.getLabel(), p.getLabelAr(), p.getCategory(), p.getValueType(),
                        p.getDefaultValue(), p.getUnit(),
                        readJsonList(p.getOptionsJson(), new TypeReference<>() {}),
                        p.isRequired(), p.getHelpText(), p.getHelpTextAr(), p.getStepCode(),
                        p.isVisibleFront(), p.getDisplayOrder(), p.isActive()
                )).toList();

        List<RuleItem> ruleItems = rules.findByVersionIdOrderByDisplayOrderAscIdAsc(versionId).stream()
                .map(r -> new RuleItem(
                        r.getId(), r.getCode(), r.getRuleType(), r.getLabel(), r.getLabelAr(),
                        r.getTargetPopulation(), r.getOperator(), r.getReferenceValue(), r.getEffect(),
                        r.getFailureMessage(), r.getFailureMessageAr(), r.getDisplayOrder(), r.isActive(),
                        r.getAdherentField()
                )).toList();

        List<DocumentItem> docItems = documents.findByVersionIdOrderByDisplayOrderAscIdAsc(versionId).stream()
                .map(d -> new DocumentItem(
                        d.getId(), d.getCode(), d.getLabel(), d.getLabelAr(), d.getDescription(), d.getDescriptionAr(),
                        d.isMandatory(), d.getDocumentPhase(), d.getExtensions(), d.getMaxSizeBytes(),
                        d.getCondition(), d.getDisplayOrder()
                )).toList();

        List<WizardStepItem> stepItems = frontSteps.findByVersionIdOrderByStepOrderAscIdAsc(versionId).stream()
                .map(s -> new WizardStepItem(
                        s.getId(), s.getCode(), s.getStepType(), s.getLabel(), s.getLabelAr(),
                        s.getDescription(), s.getDescriptionAr(), s.getConsentText(), s.getConsentTextAr(),
                        s.isMandatory(), s.getStepOrder(), s.getCondition(), s.isActive()
                )).toList();

        List<WorkflowStepItem> wfItems = workflowSteps.findByVersionIdOrderByStepOrderAscIdAsc(versionId).stream()
                .map(w -> new WorkflowStepItem(
                        w.getId(), w.getCode(), w.getBackofficeLabel(), w.getFrontofficeLabel(), w.getFrontofficeLabelAr(),
                        w.getFrontDescription(), w.getFrontDescriptionAr(), w.getStepOrder(), w.getResponsibleRole(),
                        w.getExpectedMemberAction(), w.getSlaDays(), w.getCondition(), w.getBadgeKind(),
                        w.isInitialState(), w.isFinalState(),
                        readJsonList(w.getTransitionsJson(), new TypeReference<>() {})
                )).toList();

        return new ParametricConfigDto(
                pv.getCampaignTitle(),
                pv.getCampaignTitleAr(),
                pv.getStartDate(),
                pv.getStartTime(),
                pv.getEndDate(),
                pv.getEndTime(),
                pv.getDescription(),
                pv.getDescriptionAr(),
                pv.getAnnualRate() != null ? pv.getAnnualRate().stripTrailingZeros().toPlainString() : "0",
                str(pv.getBudget()),
                pv.isAllowWithdrawal(),
                wStatuses,
                advs,
                rangeItems,
                repItems,
                chargeItems,
                paramItems,
                ruleItems,
                docItems,
                stepItems,
                wfItems,
                defaultUpper(pv.getNature(), "PRET"),
                pv.getMaxPlaces(),
                str(pv.getBudgetPret()),
                str(pv.getBudgetDon()),
                pv.getPlacesPret(),
                pv.getPlacesDon(),
                defaultUpper(pv.getProcessingMode(), "MANUAL"),
                pv.getSharedQuota() != null ? pv.getSharedQuota() : true,
                defaultUpper(pv.getQuotaMode(), "BUDGET"),
                str(pv.getPreviousBudget()),
                str(pv.getBudgetAugmentation()),
                pv.getPrimeFirstDueShift() != null ? pv.getPrimeFirstDueShift() : 0,
                defaultUpper(pv.getNotaryRibPhase(), "NONE"),
                readJsonList(pv.getBudgetAugmentationsJson(), new TypeReference<>() {}),
                readJsonList(pv.getPlacesAugmentationsJson(), new TypeReference<>() {})
        );
    }

    public void deleteAllChildrenOfVersion(Long versionId) {
        // Respecter l'ordre enfant -> parent pour les clés étrangères
        repayments.deleteByVersionId(versionId);
        repayments.flush();
        ranges.deleteByVersionId(versionId);
        charges.deleteByVersionId(versionId);
        parameters.deleteByVersionId(versionId);
        rules.deleteByVersionId(versionId);
        documents.deleteByVersionId(versionId);
        frontSteps.deleteByVersionId(versionId);
        workflowSteps.deleteByVersionId(versionId);
        ranges.flush();
    }

    public VersionSummaryResponse toVersionSummary(PretPrestationVersion v) {
        Long vid = v.getId();
        return new VersionSummaryResponse(
                vid,
                v.getVersionNumber(),
                v.getCampaignTitle(),
                v.getCampaignTitleAr(),
                v.getStatus(),
                v.getStartDate(),
                v.getStartTime(),
                v.getEndDate(),
                v.getEndTime(),
                v.getAnnualRate() != null ? v.getAnnualRate().stripTrailingZeros().toPlainString() : "0",
                str(v.getBudget()),
                frontSteps.findByVersionIdOrderByStepOrderAscIdAsc(vid).size(),
                workflowSteps.findByVersionIdOrderByStepOrderAscIdAsc(vid).size(),
                parameters.findByVersionIdOrderByDisplayOrderAscIdAsc(vid).size(),
                rules.findByVersionIdOrderByDisplayOrderAscIdAsc(vid).size(),
                defaultUpper(v.getNature(), "PRET")
        );
    }

    private String cleanTime(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        if (t.isEmpty()) return null;
        if (t.matches("^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$")) {
            return t.substring(0, 5);
        }
        throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_TIME_FORMAT",
                "Format d’heure invalide (format 24h attendu : HH:mm).");
    }

    private <T> List<T> readJsonList(String json, TypeReference<List<T>> typeRef) {
        if (json == null || json.isBlank()) return List.of();
        try {
            List<T> list = mapper.readValue(json, typeRef);
            return list != null ? list : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }

    private String writeJsonSafe(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    private static BigDecimal decimalOrZero(String s, int scale) {
        BigDecimal d = optDecimal(s, scale);
        return d != null ? d : BigDecimal.ZERO.setScale(scale, RoundingMode.HALF_UP);
    }

    private static BigDecimal optDecimal(String s, int scale) {
        if (s == null || s.isBlank()) return null;
        try {
            return new BigDecimal(s.trim().replace(",", ".")).setScale(scale, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_NUMBER", "Valeur numérique invalide : " + s);
        }
    }

    private static String str(BigDecimal d) {
        return d == null ? null : d.stripTrailingZeros().toPlainString();
    }

    private static String clean(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private static String defaultUpper(String v, String fallback) {
        return v == null || v.isBlank() ? fallback : v.trim().toUpperCase(Locale.ROOT);
    }
}
