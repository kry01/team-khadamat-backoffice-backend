package ma.gov.finances.fos.backendprestation.pret.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.gov.finances.fos.backendprestation.model.Profil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class PretBackofficeDtos {
    private PretBackofficeDtos() {}

    // ===== SHARED 8-SECTION PARAMETRIC CONFIGURATION =====
    public record AdvantageItem(
            String icon,
            String titleFr,
            String titleAr,
            String descFr,
            String descAr
    ) {}

    public record QuotaAugmentationEntry(
            String previousValue,
            String addedAmount,
            String newTotal,
            String createdAt
    ) {}

    public record RangeItem(
            Long id,
            String label,
            String labelAr,
            Integer minGrade,
            Integer maxGrade,
            String minAmount,
            String maxAmount,
            String stepAmount,
            Integer maxYears,
            Integer displayOrder,
            Integer maxMonths,
            String benefitKind,
            String beneficiaryType,
            String calculationMode,
            String percentageRate,
            Integer allocatedPlaces,
            String allocatedBudget,
            String previousAllocatedBudget,
            String allocatedBudgetAugmentation,
            List<QuotaAugmentationEntry> allocatedBudgetAugmentations,
            List<QuotaAugmentationEntry> allocatedPlacesAugmentations
    ) {
        public RangeItem(
                Long id, String label, String labelAr, Integer minGrade, Integer maxGrade,
                String minAmount, String maxAmount, String stepAmount, Integer maxYears,
                Integer displayOrder, Integer maxMonths, String benefitKind, String beneficiaryType,
                String calculationMode, String percentageRate, Integer allocatedPlaces,
                String allocatedBudget, String previousAllocatedBudget, String allocatedBudgetAugmentation
        ) {
            this(id, label, labelAr, minGrade, maxGrade, minAmount, maxAmount, stepAmount, maxYears,
                    displayOrder, maxMonths, benefitKind, beneficiaryType, calculationMode, percentageRate,
                    allocatedPlaces, allocatedBudget, previousAllocatedBudget, allocatedBudgetAugmentation,
                    null, null);
        }
    }

    public record RepaymentItem(
            Long id,
            String beneficiaryType,
            String mode,
            Integer minInstalments,
            Integer maxInstalments,
            String frequency,
            Integer minGrade,
            Integer maxGrade,
            String amountCap,
            Long rangeId,
            Integer rangeIndex
    ) {
        public RepaymentItem(
                Long id,
                String beneficiaryType,
                String mode,
                Integer minInstalments,
                Integer maxInstalments,
                String frequency,
                Integer minGrade,
                Integer maxGrade,
                String amountCap
        ) {
            this(id, beneficiaryType, mode, minInstalments, maxInstalments, frequency, minGrade, maxGrade, amountCap, null, null);
        }
    }

    public record ChargeItem(
            Long id,
            String code,
            String chargeType,
            String ratePercent,
            String fixedAmount,
            String minCapital,
            String maxCapital,
            String beneficiaryType,
            String description,
            String descriptionAr,
            boolean toConfirm,
            String conditionField,
            String conditionOperator,
            String conditionValue,
            String conditionValueMax
    ) {
        public ChargeItem(
                Long id,
                String code,
                String chargeType,
                String ratePercent,
                String fixedAmount,
                String minCapital,
                String maxCapital,
                String beneficiaryType,
                String description,
                String descriptionAr,
                boolean toConfirm
        ) {
            this(id, code, chargeType, ratePercent, fixedAmount, minCapital, maxCapital,
                    beneficiaryType, description, descriptionAr, toConfirm, null, null, null, null);
        }
    }

    public record CustomParamItem(
            Long id,
            String code,
            String label,
            String labelAr,
            String category,
            String valueType,
            String defaultValue,
            String unit,
            List<String> options,
            boolean required,
            String helpText,
            String helpTextAr,
            String stepCode,
            boolean visibleFront,
            Integer displayOrder,
            boolean active
    ) {}

    public record RuleItem(
            Long id,
            String code,
            String ruleType,
            String label,
            String labelAr,
            String targetPopulation,
            String operator,
            String referenceValue,
            String effect,
            String failureMessage,
            String failureMessageAr,
            Integer displayOrder,
            boolean active,
            String adherentField
    ) {
        public RuleItem(
                Long id,
                String code,
                String ruleType,
                String label,
                String labelAr,
                String targetPopulation,
                String operator,
                String referenceValue,
                String effect,
                String failureMessage,
                String failureMessageAr,
                Integer displayOrder,
                boolean active
        ) {
            this(id, code, ruleType, label, labelAr, targetPopulation, operator, referenceValue,
                    effect, failureMessage, failureMessageAr, displayOrder, active, null);
        }
    }

    public record DocumentItem(
            Long id,
            String code,
            String label,
            String labelAr,
            String description,
            String descriptionAr,
            boolean mandatory,
            String documentPhase,
            String extensions,
            Long maxSizeBytes,
            String condition,
            Integer displayOrder
    ) {}

    public record WizardStepItem(
            Long id,
            String code,
            String stepType,
            String label,
            String labelAr,
            String description,
            String descriptionAr,
            String consentText,
            String consentTextAr,
            boolean mandatory,
            Integer stepOrder,
            String condition,
            boolean active
    ) {}

    public record TransitionItem(
            String actionCode,
            String actionLabel,
            String targetStateCode,
            String requiredPermission,
            boolean requiresReason,
            boolean requiresComment
    ) {}

    public record WorkflowStepItem(
            Long id,
            String code,
            String backofficeLabel,
            String frontofficeLabel,
            String frontofficeLabelAr,
            String frontDescription,
            String frontDescriptionAr,
            Integer stepOrder,
            String responsibleRole,
            String expectedMemberAction,
            Integer slaDays,
            String condition,
            String badgeKind,
            boolean initialState,
            boolean finalState,
            List<TransitionItem> transitions
    ) {}

    /** Reusable 8-section parametric blueprint shared by both Type de prestation and PrestationVersion. */
    public record ParametricConfigDto(
            String campaignTitle,
            String campaignTitleAr,
            LocalDate startDate,
            String startTime,
            LocalDate endDate,
            String endTime,
            String description,
            String descriptionAr,
            String annualRate,
            String budget,
            boolean allowWithdrawal,
            List<String> withdrawalStatuses,
            List<AdvantageItem> advantages,
            List<RangeItem> amountRanges,
            List<RepaymentItem> repaymentOptions,
            List<ChargeItem> charges,
            List<CustomParamItem> customParameters,
            List<RuleItem> eligibilityRules,
            List<DocumentItem> requiredDocuments,
            List<WizardStepItem> frontSteps,
            List<WorkflowStepItem> workflowSteps,
            String nature,
            Integer maxPlaces,
            String budgetPret,
            String budgetDon,
            Integer placesPret,
            Integer placesDon,
            String processingMode,
            Boolean sharedQuota,
            String quotaMode,
            String previousBudget,
            String budgetAugmentation,
            Integer primeFirstDueShift,
            String notaryRibPhase,
            List<QuotaAugmentationEntry> budgetAugmentations,
            List<QuotaAugmentationEntry> placesAugmentations
    ) {
        public ParametricConfigDto(
                String campaignTitle, String campaignTitleAr, LocalDate startDate, String startTime,
                LocalDate endDate, String endTime, String description, String descriptionAr,
                String annualRate, String budget, boolean allowWithdrawal, List<String> withdrawalStatuses,
                List<AdvantageItem> advantages, List<RangeItem> amountRanges, List<RepaymentItem> repaymentOptions,
                List<ChargeItem> charges, List<CustomParamItem> customParameters, List<RuleItem> eligibilityRules,
                List<DocumentItem> requiredDocuments, List<WizardStepItem> frontSteps, List<WorkflowStepItem> workflowSteps,
                String nature, Integer maxPlaces, String budgetPret, String budgetDon, Integer placesPret,
                Integer placesDon, String processingMode, Boolean sharedQuota, String quotaMode,
                String previousBudget, String budgetAugmentation, Integer primeFirstDueShift, String notaryRibPhase
        ) {
            this(campaignTitle, campaignTitleAr, startDate, startTime, endDate, endTime, description, descriptionAr,
                    annualRate, budget, allowWithdrawal, withdrawalStatuses, advantages, amountRanges, repaymentOptions,
                    charges, customParameters, eligibilityRules, requiredDocuments, frontSteps, workflowSteps,
                    nature, maxPlaces, budgetPret, budgetDon, placesPret, placesDon, processingMode, sharedQuota,
                    quotaMode, previousBudget, budgetAugmentation, primeFirstDueShift, notaryRibPhase, null, null);
        }
    }

    // ===== TYPE PRESTATION (STANDALONE TEMPLATE BLUEPRINT) =====
    public record TypePrestationResponse(
            Long id,
            String code,
            String label,
            String labelAr,
            String description,
            String icon,
            int frontStepsCount,
            int workflowStepsCount,
            int customParamsCount,
            int rulesCount,
            ParametricConfigDto templateConfig
    ) {}

    public record SaveTypePrestationRequest(
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 160) String label,
            @Size(max = 160) String labelAr,
            @Size(max = 500) String description,
            @Size(max = 40) String icon,
            ParametricConfigDto templateConfig
    ) {}

    // ===== PRESTATION & VERSIONS (ISOLATED FROM TYPE TEMPLATES) =====
    public record VersionSummaryResponse(
            Long id,
            String versionNumber,
            String campaignTitle,
            String campaignTitleAr,
            String status,
            LocalDate startDate,
            String startTime,
            LocalDate endDate,
            String endTime,
            String annualRate,
            String budget,
            int frontStepsCount,
            int workflowStepsCount,
            int customParamsCount,
            int rulesCount,
            String nature
    ) {}

    public record PrestationResponse(
            Long id,
            Long version,
            String templateLabel,
            String code,
            String label,
            String labelAr,
            String tagline,
            String taglineAr,
            String description,
            String descriptionAr,
            String icon,
            String color,
            String badge,
            String badgeAr,
            Integer displayOrder,
            boolean active,
            LocalDateTime createdAtUtc,
            List<VersionSummaryResponse> versions,
            long demandesCount,
            boolean deletable,
            String structureCode,
            String structureLabel,
            String dossierPrefix,
            Integer dossierStartNumber,
            Integer dossierLastSequence
    ) {}

    public record SavePrestationRequest(
            Long templateTypeId,
            @NotBlank @Size(max = 50) String code,
            @NotBlank @Size(max = 200) String label,
            @Size(max = 200) String labelAr,
            @Size(max = 300) String tagline,
            @Size(max = 300) String taglineAr,
            @Size(max = 2000) String description,
            @Size(max = 2000) String descriptionAr,
            @Size(max = 40) String icon,
            @Size(max = 30) String color,
            @Size(max = 80) String badge,
            @Size(max = 80) String badgeAr,
            Integer displayOrder,
            boolean active,
            @Size(max = 60) String structureCode,
            @Size(max = 20) String dossierPrefix,
            Integer dossierStartNumber
    ) {}

    public record CreateVersionRequest(
            @NotBlank @Size(max = 40) String versionNumber,
            @NotBlank @Size(max = 200) String campaignTitle,
            @Size(max = 200) String campaignTitleAr,
            Long cloneFromVersionId,
            Long templateTypeId
    ) {}

    public record VersionDetailResponse(
            Long prestationId,
            Long versionId,
            Long versionLock,
            boolean prestationActive,
            String templateLabel,
            String code,
            String label,
            String labelAr,
            String versionNumber,
            String status,
            ParametricConfigDto config,
            List<VersionSummaryResponse> siblingVersions
    ) {}

    public record SaveVersionFullRequest(
            @NotNull Long versionLock,
            @NotNull ParametricConfigDto config
    ) {}

    // ===== ROLES & PERMISSIONS =====
    public record PermissionResponse(
            Long id,
            String code,
            String label,
            String groupName,
            Integer displayOrder
    ) {}

    public record RoleResponse(
            Long id,
            String code,
            String name,
            String description,
            boolean systemRole,
            boolean permissionsLocked,
            boolean active,
            long assignedUsersCount,
            List<String> permissions,
            Long parentRoleId,
            String parentRoleName,
            String structureCode,
            String structureLabel
    ) {}

    public record CreateRoleRequest(
            @NotBlank @Size(min = 2, max = 50) String code,
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description,
            List<String> permissions,
            Long parentRoleId,
            @Size(max = 60) String structureCode
    ) {}

    public record UpdateRoleRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description,
            @Size(max = 60) String structureCode
    ) {}

    public record SaveRolePermissionsRequest(
            @NotNull List<String> permissions
    ) {}

    public record MyAccessResponse(
            Long userId,
            String username,
            String displayName,
            Profil profil,
            List<String> roleCodes,
            List<String> roleNames,
            List<String> permissions,
            String structureCode,
            String structureLabel,
            Integer niveauIntervention,
            boolean canBatchSendToDaf,
            List<String> allowedStructureCodes,
            List<String> allowedStructureLabels,
            boolean globalStructureScope
    ) {}

    // ===== UTILISATEURS (BACK-OFFICE GESTIONNAIRES) =====
    public record PretUserResponse(
            Long id,
            String matricule,
            String nom,
            String prenom,
            String displayName,
            String username,
            String email,
            Profil profil,
            String profilLibelle,
            boolean actif,
            LocalDateTime dateCreation,
            LocalDateTime derniereConnexion,
            List<Long> roleIds,
            List<String> roleNames,
            String structureCode,
            String structureLabel,
            Integer niveauIntervention
    ) {}

    public record CreatePretUserRequest(
            @NotBlank @Size(max = 60) String matricule,
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Size(max = 80) String username,
            @NotBlank @Size(min = 6, max = 120) String password,
            @Email @Size(max = 180) String email,
            @NotNull Profil profil,
            List<Long> roleIds,
            @Size(max = 60) String structureCode,
            Integer niveauIntervention
    ) {}

    public record UpdatePretUserRequest(
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @Email @Size(max = 180) String email,
            @NotNull Profil profil,
            List<Long> roleIds,
            @Size(max = 60) String structureCode,
            Integer niveauIntervention
    ) {}

    public record ResetPretUserPasswordRequest(
            @NotBlank @Size(min = 6, max = 120) String nouveauPassword
    ) {}

    // ===== PARAMÈTRES / RÉFÉRENTIELS DES LISTES DÉROULANTES =====
    public record ReferentielItemResponse(
            Long id,
            String listCode,
            String parentCode,
            String code,
            String label,
            String labelAr,
            Integer displayOrder,
            boolean active
    ) {}

    public record RuleTypeReferentielResponse(
            Long id,
            String code,
            String label,
            String labelAr,
            Integer displayOrder,
            boolean active,
            List<ReferentielItemResponse> linkedValues
    ) {}

    public record ReferentielCatalogResponse(
            List<RuleTypeReferentielResponse> eligibilityRuleTypes,
            List<ReferentielItemResponse> echelles,
            List<ReferentielItemResponse> chargeTypes,
            List<ReferentielItemResponse> frontStepTypes,
            List<ReferentielItemResponse> workflowRoles,
            List<ReferentielItemResponse> rejectionReasons,
            List<ReferentielItemResponse> structuresMetier
    ) {}

    public record SaveReferentielRequest(
            @NotBlank @Size(max = 60) String listCode,
            @Size(max = 80) String parentCode,
            @Size(max = 80) String code,
            @NotBlank @Size(max = 220) String label,
            @Size(max = 220) String labelAr,
            Integer displayOrder,
            Boolean active,
            List<Long> prestationIds
    ) {}

    public record UpdateReferentielRequest(
            @NotBlank @Size(max = 220) String label,
            @Size(max = 220) String labelAr,
            Integer displayOrder,
            Boolean active,
            List<Long> prestationIds
    ) {}
}
