package ma.gov.finances.fos.backendprestation.pret.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class PretDemandeDtos {
    private PretDemandeDtos() {}

    public record BoBatchActionOption(
            String actionCode,
            String actionLabel,
            String targetStateCode,
            String targetBackofficeLabel,
            boolean requiresReason,
            boolean requiresComment
    ) {}

    public record BoPrestationFilterOption(
            Long id,
            String code,
            String label,
            String structureCode,
            String structureLabel,
            boolean active,
            long demandesCount,
            List<Integer> availableYears
    ) {}

    public record BoDemandeFilterMetadata(
            List<BoPrestationFilterOption> prestations,
            List<Integer> years
    ) {}

    public record BoDemandeListItem(
            Long id,
            String dossierNumber,
            Long versionId,
            Long prestationId,
            String prestationCode,
            String prestationLabel,
            String campaignTitle,
            String nature,
            Long memberId,
            Integer memberMatricule,
            String memberName,
            String memberGrade,
            BigDecimal requestedAmount,
            Integer instalments,
            BigDecimal instalmentAmount,
            BigDecimal netDisbursed,
            String statusCode,
            String backofficeLabel,
            String frontofficeLabel,
            String responsibleRole,
            String badgeKind,
            boolean finalState,
            LocalDate submittedDate,
            LocalDateTime updatedAtUtc,
            String structureCode,
            String structureLabel,
            boolean canSendToDaf,
            List<BoBatchActionOption> availableActions
    ) {}

    public record BoAvailableTransition(
            String actionCode,
            String actionLabel,
            String targetStateCode,
            String targetBackofficeLabel,
            String requiredPermission,
            boolean requiresReason,
            boolean requiresComment,
            boolean allowedForCurrentUser
    ) {}

    public record BoWorkflowStage(
            String code,
            String backofficeLabel,
            String responsibleRole,
            Integer stepOrder,
            String condition,
            String badgeKind,
            boolean initialState,
            boolean finalState,
            String progressState // DONE | CURRENT | UPCOMING
    ) {}

    public record BoDemandeDocument(
            Long demandeDocumentId,
            Long requiredDocumentId,
            String nature,
            boolean mandatory,
            Long latestFileId,
            String latestFileName,
            Integer latestVersionNumber,
            String latestStatus,
            LocalDateTime uploadedAtUtc
    ) {}

    public record BoDemandeHistory(
            Long id,
            String previousStatus,
            String newStatus,
            String backofficeLabel,
            String actorName,
            String actorRole,
            String comment,
            LocalDateTime actionAtUtc
    ) {}

    public record BoDemandeRuleEval(
            Long id,
            Long ruleId,
            String ruleLabel,
            String result,
            String examinedValue,
            String comment
    ) {}

    public record BoDemandeConsent(
            Long id,
            String consentType,
            boolean accepted,
            String consentText,
            LocalDateTime acceptedAtUtc
    ) {}

    public record BoScheduleLine(
            Integer number,
            LocalDate dueDate,
            BigDecimal amount,
            BigDecimal principal,
            BigDecimal charges,
            String status,
            BigDecimal remainingBalance
    ) {}

    public record BoContract(
            Long id,
            String contractNumber,
            BigDecimal grantedAmount,
            Integer instalments,
            BigDecimal rate,
            BigDecimal fees,
            BigDecimal insurance,
            BigDecimal contribution,
            LocalDate effectiveDate,
            String status,
            List<BoScheduleLine> schedule
    ) {}

    public record BoDemandeDetail(
            BoDemandeListItem summary,
            String memberEmail,
            String memberGsm,
            String memberCin,
            String memberDirection,
            String memberPopulation,
            String ribSnapshot,
            Integer gradeSnapshot,
            String repaymentMode,
            String purpose,
            String notarySurname,
            String notaryGivenName,
            String notaryEmail,
            String notaryPhone,
            String notaryAddress,
            String notaryRib,
            BigDecimal processingFee,
            BigDecimal insuranceAmount,
            LocalDate startDate,
            LocalDate endDate,
            String lastMessage,
            Map<String, String> customParameters,
            List<BoDemandeDocument> documents,
            List<BoDemandeConsent> consents,
            List<BoDemandeRuleEval> ruleEvaluations,
            List<BoDemandeHistory> history,
            List<BoAvailableTransition> availableTransitions,
            List<BoWorkflowStage> workflowStages,
            BoContract contract,
            List<BoScheduleLine> previewSchedule,
            String notaryRibPhase,
            boolean canEditNotaryRib
    ) {}

    public record ExecuteTransitionRequest(
            @NotBlank String actionCode,
            String reasonCode,
            String comment
    ) {}

    public record UpdateNotaryRequest(
            String notarySurname,
            String notaryGivenName,
            String notaryEmail,
            String notaryPhone,
            String notaryAddress,
            @NotBlank String notaryRib
    ) {}

    public record BatchSendToDafRequest(
            List<Long> demandeIds,
            String comment
    ) {}

    public record BatchSendToDafResponse(
            int succeededCount,
            List<String> errors
    ) {}

    public record BatchTransitionRequest(
            List<Long> demandeIds,
            @NotBlank String actionCode,
            String reasonCode,
            String comment
    ) {}

    public record BatchTransitionResponse(
            int succeededCount,
            List<String> errors
    ) {}
}
