package ma.gov.finances.fos.backendprestation.pret.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.Profil;
import ma.gov.finances.fos.backendprestation.model.SituationAdherent;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.MyAccessResponse;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.TransitionItem;
import ma.gov.finances.fos.backendprestation.pret.dto.PretDemandeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.exception.PretApiException;
import ma.gov.finances.fos.backendprestation.pret.model.*;
import ma.gov.finances.fos.backendprestation.pret.repository.*;
import ma.gov.finances.fos.backendprestation.repository.AdherentRepository;
import ma.gov.finances.fos.backendprestation.repository.SituationAdherentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PretDemandeBackofficeService {

    private static final ZoneId CASABLANCA = ZoneId.of("Africa/Casablanca");
    private static final Set<String> PRIME_MONTHS = Set.of("2", "4", "6", "8", "10", "12");
    private static final Set<String> QC_RELEASING_STATUSES = Set.of(
            "BROUILLON", "REJETE", "REJETE_METIER", "CONFIRMATION_REJETEE",
            "DESISTE", "ANNULE", "SOLDE", "REMBOURSE_ANTICIPE"
    );

    @Value("${file.upload-dir:C:/upload}")
    private String uploadDir;

    private final PretDemandeRepository demandeRepo;
    private final PretDemandeAdherentSnapshotRepository adherentSnapshotRepo;
    private final PretPrestationVersionRepository versionRepo;
    private final PretPrestationRepository prestationRepo;
    private final PretWorkflowEtapeRepository workflowRepo;
    private final PretEtapeParcoursFrontRepository frontStepRepo;
    private final PretRegleEligibiliteRepository ruleRepo;
    private final PretDemandeDocumentRepository demandeDocRepo;
    private final PretDocumentVersionRepository docVersionRepo;
    private final PretFichierStockeRepository fileRepo;
    private final PretDemandeConsentementRepository consentRepo;
    private final PretEvaluationRegleRepository evalRepo;
    private final PretDemandeStatutHistoriqueRepository historyRepo;
    private final PretContratRepository contratRepo;
    private final PretEcheancierRepository echeancierRepo;
    private final PretEcheanceRepository echeanceRepo;
    private final AdherentRepository adherentRepo;
    private final SituationAdherentRepository situationRepo;
    private final PretRoleService roleService;
    private final PretReferentielService referentielService;
    private final ObjectMapper mapper;

    public PretDemandeBackofficeService(
            PretDemandeRepository demandeRepo,
            PretDemandeAdherentSnapshotRepository adherentSnapshotRepo,
            PretPrestationVersionRepository versionRepo,
            PretPrestationRepository prestationRepo,
            PretWorkflowEtapeRepository workflowRepo,
            PretEtapeParcoursFrontRepository frontStepRepo,
            PretRegleEligibiliteRepository ruleRepo,
            PretDemandeDocumentRepository demandeDocRepo,
            PretDocumentVersionRepository docVersionRepo,
            PretFichierStockeRepository fileRepo,
            PretDemandeConsentementRepository consentRepo,
            PretEvaluationRegleRepository evalRepo,
            PretDemandeStatutHistoriqueRepository historyRepo,
            PretContratRepository contratRepo,
            PretEcheancierRepository echeancierRepo,
            PretEcheanceRepository echeanceRepo,
            AdherentRepository adherentRepo,
            SituationAdherentRepository situationRepo,
            PretRoleService roleService,
            PretReferentielService referentielService,
            ObjectMapper mapper
    ) {
        this.demandeRepo = demandeRepo;
        this.adherentSnapshotRepo = adherentSnapshotRepo;
        this.versionRepo = versionRepo;
        this.prestationRepo = prestationRepo;
        this.workflowRepo = workflowRepo;
        this.frontStepRepo = frontStepRepo;
        this.ruleRepo = ruleRepo;
        this.demandeDocRepo = demandeDocRepo;
        this.docVersionRepo = docVersionRepo;
        this.fileRepo = fileRepo;
        this.consentRepo = consentRepo;
        this.evalRepo = evalRepo;
        this.historyRepo = historyRepo;
        this.contratRepo = contratRepo;
        this.echeancierRepo = echeancierRepo;
        this.echeanceRepo = echeanceRepo;
        this.adherentRepo = adherentRepo;
        this.situationRepo = situationRepo;
        this.roleService = roleService;
        this.referentielService = referentielService;
        this.mapper = mapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void backfillDemandeMatricules() {
        List<PretDemande> missing = demandeRepo.findByMatriculeIsNull();
        if (missing.isEmpty()) return;
        Map<Long, Adherent> adherents = adherentRepo.findAll().stream()
                .collect(Collectors.toMap(Adherent::getId, a -> a));
        List<PretDemande> updated = new ArrayList<>();
        for (PretDemande d : missing) {
            Adherent adh = adherents.get(d.getMemberId());
            if (adh != null && adh.getMatricule() != null) {
                d.setMatricule(adh.getMatricule());
                updated.add(d);
            }
        }
        if (!updated.isEmpty()) {
            demandeRepo.saveAll(updated);
        }
    }

    @Transactional(readOnly = true)
    public BoDemandeFilterMetadata getFilterMetadata(Authentication auth) {
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        Map<String, String> structureLabels = referentielService.getStructureLabelMap();

        List<PretPrestation> accessiblePrestations = prestationRepo.findAll().stream()
                .filter(p -> access == null || roleService.canAccessStructure(access, p.getStructureCode()))
                .sorted(Comparator.comparing(
                                (PretPrestation p) -> p.getDisplayOrder() != null ? p.getDisplayOrder() : Integer.MAX_VALUE)
                        .thenComparing(PretPrestation::getId))
                .toList();

        Map<Long, PretPrestationVersion> versions = versionRepo.findAll().stream()
                .collect(Collectors.toMap(PretPrestationVersion::getId, v -> v));

        Map<Long, Long> countByPrestation = new HashMap<>();
        Map<Long, Set<Integer>> yearsByPrestation = new HashMap<>();
        Set<Integer> allYears = new TreeSet<>(Comparator.reverseOrder());
        allYears.add(LocalDate.now(CASABLANCA).getYear());

        for (PretPrestationVersion ver : versions.values()) {
            if (ver.getPrestationId() == null) continue;
            if (ver.getStartDate() != null) {
                yearsByPrestation.computeIfAbsent(ver.getPrestationId(), k -> new TreeSet<>(Comparator.reverseOrder()))
                        .add(ver.getStartDate().getYear());
                allYears.add(ver.getStartDate().getYear());
            }
            if (ver.getVersionNumber() != null && ver.getVersionNumber().length() >= 4) {
                String prefix = ver.getVersionNumber().trim().substring(0, 4);
                if (prefix.matches("\\d{4}")) {
                    int y = Integer.parseInt(prefix);
                    if (y >= 2000 && y <= 2100) {
                        yearsByPrestation.computeIfAbsent(ver.getPrestationId(), k -> new TreeSet<>(Comparator.reverseOrder()))
                                .add(y);
                        allYears.add(y);
                    }
                }
            }
        }

        for (PretDemande d : demandeRepo.findAll()) {
            PretPrestationVersion ver = versions.get(d.getVersionId());
            if (ver == null || ver.getPrestationId() == null) continue;
            Long pid = ver.getPrestationId();
            countByPrestation.merge(pid, 1L, Long::sum);
            Integer y = resolveDemandeYear(d, ver);
            if (y != null) {
                yearsByPrestation.computeIfAbsent(pid, k -> new TreeSet<>(Comparator.reverseOrder())).add(y);
                allYears.add(y);
            }
        }

        List<BoPrestationFilterOption> options = accessiblePrestations.stream()
                .map(p -> {
                    String sCode = !isBlank(p.getStructureCode()) ? p.getStructureCode().trim().toUpperCase(Locale.ROOT) : null;
                    String sLabel = sCode != null ? structureLabels.getOrDefault(sCode, sCode) : null;
                    List<Integer> pYears = new ArrayList<>(yearsByPrestation.getOrDefault(p.getId(), Set.of()));
                    return new BoPrestationFilterOption(
                            p.getId(),
                            p.getCode(),
                            p.getLabel(),
                            sCode,
                            sLabel,
                            p.isActive(),
                            countByPrestation.getOrDefault(p.getId(), 0L),
                            pYears
                    );
                })
                .toList();

        return new BoDemandeFilterMetadata(options, new ArrayList<>(allYears));
    }

    private Integer resolveDemandeYear(PretDemande d, PretPrestationVersion ver) {
        if (d.getSubmittedDate() != null) return d.getSubmittedDate().getYear();
        if (d.getCreatedDate() != null) return d.getCreatedDate().getYear();
        if (ver != null && ver.getStartDate() != null) return ver.getStartDate().getYear();
        return null;
    }

    @Transactional(readOnly = true)
    public List<BoDemandeListItem> listDemandes(
            String search,
            String status,
            Long prestationId,
            Integer year,
            Authentication auth
    ) {
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        List<PretDemande> all = demandeRepo.findAllByOrderByIdDesc();
        String q = search != null ? search.trim().toLowerCase(Locale.ROOT) : "";
        String stFilter = status != null && !"all".equalsIgnoreCase(status) ? status.trim().toUpperCase(Locale.ROOT) : "";

        Map<Long, PretPrestationVersion> versions = versionRepo.findAll().stream()
                .collect(Collectors.toMap(PretPrestationVersion::getId, v -> v));
        Map<Long, PretPrestation> prestations = prestationRepo.findAll().stream()
                .collect(Collectors.toMap(PretPrestation::getId, p -> p));
        Map<Long, Adherent> adherents = adherentRepo.findAll().stream()
                .collect(Collectors.toMap(Adherent::getId, a -> a));
        Map<String, String> structureLabels = referentielService.getStructureLabelMap();

        List<BoDemandeListItem> items = new ArrayList<>();
        for (PretDemande d : all) {
            if (!stFilter.isEmpty() && !stFilter.equalsIgnoreCase(d.getStatus())) {
                continue;
            }
            PretPrestationVersion ver = versions.get(d.getVersionId());
            PretPrestation pres = ver != null ? prestations.get(ver.getPrestationId()) : null;
            if (access != null && !roleService.canAccessStructure(access, pres != null ? pres.getStructureCode() : null)) {
                continue;
            }
            if (prestationId != null && (pres == null || !prestationId.equals(pres.getId()))) {
                continue;
            }
            if (year != null) {
                Integer dYear = resolveDemandeYear(d, ver);
                if (dYear == null || !year.equals(dYear)) {
                    continue;
                }
            }
            Adherent adh = adherents.get(d.getMemberId());
            BoDemandeListItem item = toListItem(d, ver, pres, adh, structureLabels, access);

            if (!q.isEmpty()) {
                boolean matches = contains(item.dossierNumber(), q)
                        || contains(item.memberName(), q)
                        || contains(item.memberMatricule() != null ? String.valueOf(item.memberMatricule()) : null, q)
                        || contains(item.prestationLabel(), q)
                        || contains(item.prestationCode(), q)
                        || contains(item.structureLabel(), q);
                if (!matches) continue;
            }
            items.add(item);
        }
        return items;
    }

    @Transactional(readOnly = true)
    public BoDemandeDetail getDemandeDetail(Long demandeId, Authentication auth) {
        PretDemande d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "DEMANDE_NOT_FOUND",
                        "Demande introuvable."));
        MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
        assertCanAccessDemande(d, access);
        return buildDetail(d, access);
    }

    @Transactional
    public BoDemandeDetail updateNotaryInfo(Long demandeId, UpdateNotaryRequest req, Authentication auth) {
        PretDemande d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "DEMANDE_NOT_FOUND",
                        "Demande introuvable."));
        MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
        assertCanAccessDemande(d, access);
        if (!canManageNotaryRib(access)) {
            throw new PretApiException(HttpStatus.FORBIDDEN, "FORBIDDEN_NOTARY_EDIT",
                    "Seul le gestionnaire métier (ou administrateur) est autorisé à saisir le RIB du notaire.");
        }
        String cleanRib = req.notaryRib() != null ? req.notaryRib().replaceAll("\\s+", "") : "";
        if (!cleanRib.matches("\\d{24}")) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_NOTARY_RIB",
                    "Le RIB du notaire doit contenir exactement 24 chiffres.");
        }

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        d.setNotaryRib(cleanRib);
        if (req.notarySurname() != null) d.setNotarySurname(req.notarySurname().trim());
        if (req.notaryGivenName() != null) d.setNotaryGivenName(req.notaryGivenName().trim());
        if (req.notaryEmail() != null) d.setNotaryEmail(req.notaryEmail().trim());
        if (req.notaryPhone() != null) d.setNotaryPhone(req.notaryPhone().trim());
        if (req.notaryAddress() != null) d.setNotaryAddress(req.notaryAddress().trim());
        d.setUpdatedAtUtc(nowUtc);
        demandeRepo.saveAndFlush(d);

        PretDemandeStatutHistorique hist = new PretDemandeStatutHistorique();
        hist.setRequestId(d.getId());
        hist.setPreviousStatus(d.getStatus());
        hist.setNewStatus(d.getStatus());
        hist.setActorId(access.userId());
        hist.setActorName(access.displayName());
        hist.setActorRole(access.profil() != null ? access.profil().name() : "GESTIONNAIRE");
        hist.setActionAtUtc(nowUtc);
        hist.setComment("Saisie / mise à jour du RIB du notaire par le gestionnaire métier.");
        historyRepo.save(hist);

        return buildDetail(d, access);
    }

    private boolean canManageNotaryRib(MyAccessResponse access) {
        if (access == null) return false;
        if (access.profil() == Profil.ADMIN) return true;
        List<String> perms = access.permissions() != null ? access.permissions() : List.of();
        return perms.contains("business:approve") || perms.contains("business:review") || perms.contains("requests:review");
    }

    /** Retourne la phase configurée (CREATION | COMPLEMENT | NONE), avec fallback CREATION si une étape NOTARY_VALIDATION active existe. */
    private String resolveEffectiveNotaryPhase(PretPrestationVersion ver) {
        if (ver == null) return "NONE";
        String configured = ver.getNotaryRibPhase() != null
                ? ver.getNotaryRibPhase().trim().toUpperCase(Locale.ROOT)
                : "NONE";
        if (!"NONE".equals(configured) && !configured.isEmpty()) {
            return configured;
        }
        boolean hasNotaryStep = frontStepRepo.findByVersionIdOrderByStepOrderAscIdAsc(ver.getId()).stream()
                .anyMatch(s -> s.isActive() && "NOTARY_VALIDATION".equalsIgnoreCase(s.getStepType()));
        return hasNotaryStep ? "CREATION" : "NONE";
    }

    @Transactional
    public BoDemandeDetail executeTransition(Long demandeId, ExecuteTransitionRequest req, Authentication auth) {
        PretDemande d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "DEMANDE_NOT_FOUND",
                        "Demande introuvable."));
        MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
        assertCanAccessDemande(d, access);

        List<PretWorkflowEtape> wfSteps = workflowRepo.findByVersionIdOrderByStepOrderAscIdAsc(d.getVersionId());
        PretWorkflowEtape currentStep = wfSteps.stream()
                .filter(w -> w.getCode().equalsIgnoreCase(d.getStatus()))
                .findFirst()
                .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "WORKFLOW_STEP_NOT_FOUND",
                        "Étape actuelle introuvable dans le workflow paramétré."));

        List<TransitionItem> transitions = readTransitions(currentStep.getTransitionsJson());
        TransitionItem chosen = transitions.stream()
                .filter(t -> t.actionCode().equalsIgnoreCase(req.actionCode()))
                .findFirst()
                .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "INVALID_TRANSITION",
                        "Action « " + req.actionCode() + " » non autorisée depuis le statut " + d.getStatus() + "."));

        String preTargetCode = chosen.targetStateCode() != null
                ? chosen.targetStateCode().trim().toUpperCase(Locale.ROOT)
                : "";
        PretWorkflowEtape preTargetStep = wfSteps.stream()
                .filter(w -> w.getCode().equalsIgnoreCase(preTargetCode))
                .findFirst()
                .orElse(null);

        if (isDafTransmissionTransition(chosen, preTargetStep) && !roleService.canSendToDaf(access)) {
            throw new PretApiException(HttpStatus.FORBIDDEN, "FORBIDDEN_LEVEL",
                    "Action réservée au Gestionnaire métier de Niveau 2 : vous n’êtes pas autorisé à transmettre les dossiers à la DAF.");
        }

        if (!hasTransitionPermission(access, chosen, preTargetStep)) {
            throw new PretApiException(HttpStatus.FORBIDDEN, "FORBIDDEN_TRANSITION",
                    "Vous ne disposez pas de la permission requise (" + chosen.requiredPermission() + ") pour cette action.");
        }

        if (chosen.requiresReason() && isBlank(req.reasonCode()) && isBlank(req.comment())) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "REASON_REQUIRED",
                    "Un motif est obligatoire pour exécuter cette action.");
        }
        if (chosen.requiresComment() && isBlank(req.comment()) && isBlank(req.reasonCode())) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "COMMENT_REQUIRED",
                    "Un commentaire est obligatoire pour exécuter cette action.");
        }

        String targetCode = chosen.targetStateCode() != null
                ? chosen.targetStateCode().trim().toUpperCase(Locale.ROOT)
                : "";
        PretWorkflowEtape targetStep = wfSteps.stream()
                .filter(w -> w.getCode().equalsIgnoreCase(targetCode))
                .findFirst()
                .orElseThrow(() -> new PretApiException(HttpStatus.BAD_REQUEST, "TARGET_WORKFLOW_STEP_NOT_FOUND",
                        "Le statut d’arrivée « " + targetCode
                                + " » n’existe pas dans le workflow de cette prestation. Action refusée pour éviter le blocage du dossier."));

        // Vérification de la saisie du RIB du notaire par le gestionnaire métier selon la phase paramétrée
        boolean isNegativeTransition = targetCode.contains("REJET") || targetCode.contains("RESCAN")
                || targetCode.contains("DESIST") || targetCode.contains("ANNUL")
                || chosen.actionCode().toUpperCase(Locale.ROOT).contains("RETOUR");
        if (!isNegativeTransition) {
            PretPrestationVersion ver = versionRepo.findById(d.getVersionId()).orElse(null);
            String notaryPhase = resolveEffectiveNotaryPhase(ver);
            boolean hasValidNotaryRib = d.getNotaryRib() != null
                    && d.getNotaryRib().replaceAll("\\s+", "").matches("\\d{24}");

            if ("CREATION".equals(notaryPhase) && currentStep.isInitialState() && !hasValidNotaryRib) {
                throw new PretApiException(HttpStatus.BAD_REQUEST, "NOTARY_RIB_REQUIRED",
                        "Le RIB du notaire (24 chiffres) doit être saisi par le gestionnaire métier dès la création avant de valider cette étape.");
            }
            if ("COMPLEMENT".equals(notaryPhase) && !hasValidNotaryRib) {
                String curCodeU = currentStep.getCode() != null ? currentStep.getCode().toUpperCase(Locale.ROOT) : "";
                String targetRoleU = targetStep.getResponsibleRole() != null
                        ? targetStep.getResponsibleRole().trim().toUpperCase(Locale.ROOT)
                        : "";
                boolean requiresNow = curCodeU.contains("COMPLEMENT")
                        || "DAF_VALIDATOR".equals(targetRoleU)
                        || targetCode.contains("DAF")
                        || targetCode.equals("VIRE")
                        || targetStep.isFinalState();
                if (requiresNow) {
                    throw new PretApiException(HttpStatus.BAD_REQUEST, "NOTARY_RIB_REQUIRED",
                            "Le RIB du notaire (24 chiffres) doit être saisi par le gestionnaire métier avant de transmettre le dossier à la DAF.");
                }
            }
        }

        String prevStatus = d.getStatus();
        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);

        String fullComment = buildComment(chosen.actionLabel(), req.reasonCode(), req.comment());
        d.setStatus(targetCode);
        d.setAssignedManagerId(access.userId());
        d.setLastMessage(truncate(fullComment, 1000));
        d.setUpdatedAtUtc(nowUtc);
        demandeRepo.saveAndFlush(d);

        PretDemandeStatutHistorique hist = new PretDemandeStatutHistorique();
        hist.setRequestId(d.getId());
        hist.setWorkflowStepId(targetStep != null ? targetStep.getId() : null);
        hist.setPreviousStatus(prevStatus);
        hist.setNewStatus(targetCode);
        hist.setActorId(access.userId());
        hist.setActorName(access.displayName());
        hist.setActorRole(access.profil() != null ? access.profil().name() : "GESTIONNAIRE");
        hist.setActionAtUtc(nowUtc);
        hist.setComment(truncate(fullComment, 1000));
        historyRepo.save(hist);

        // Section 4 QC : Rejet métier/DAF, annulation, solde ou remboursement anticipé -> QC = QC + Montant de l'échéance
        String prevUpper = prevStatus != null ? prevStatus.trim().toUpperCase(Locale.ROOT) : "";
        String targetUpper = targetCode != null ? targetCode.trim().toUpperCase(Locale.ROOT) : "";
        if (!QC_RELEASING_STATUSES.contains(prevUpper)
                && QC_RELEASING_STATUSES.contains(targetUpper)
                && "PRIME".equalsIgnoreCase(d.getRepaymentMode())
                && d.getInstalmentAmount() != null
                && d.getInstalmentAmount().signum() > 0) {
            adherentRepo.findById(d.getMemberId()).ifPresent(adh -> {
                if (adh.getMatricule() != null) {
                    SituationAdherent sit = situationRepo.findSituationAdherentByMatricule(adh.getMatricule());
                    if (sit != null && sit.getQuotiteCessible() != null) {
                        BigDecimal updated = BigDecimal.valueOf(sit.getQuotiteCessible())
                                .add(d.getInstalmentAmount())
                                .setScale(2, RoundingMode.HALF_UP);
                        sit.setQuotiteCessible(updated.doubleValue());
                        situationRepo.save(sit);
                    }
                }
            });
        }

        // If disbursed (VIRE) and it is a PRET with instalments, auto-generate Contract + Amortization Schedule
        if ("VIRE".equalsIgnoreCase(targetCode)) {
            generateContractAndScheduleIfNeeded(d);
        }

        return buildDetail(d, access);
    }

    public record BoFileDownload(Resource resource, String originalName, String contentType) {}

    @Transactional(readOnly = true)
    public BoFileDownload downloadFile(Long fileId, Authentication auth) {
        PretFichierStocke file = fileRepo.findById(fileId)
                .orElseThrow(() -> new PretApiException(HttpStatus.NOT_FOUND, "FILE_NOT_FOUND",
                        "Fichier introuvable."));
        if (auth != null) {
            MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
            if (!roleService.isGlobalStructureScope(access)) {
                docVersionRepo.findAll().stream()
                        .filter(dv -> fileId.equals(dv.getFileId()))
                        .map(PretDocumentVersion::getRequestDocumentId)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .flatMap(demandeDocRepo::findById)
                        .map(PretDemandeDocument::getRequestId)
                        .flatMap(demandeRepo::findById)
                        .ifPresent(d -> assertCanAccessDemande(d, access));
            }
        }
        Path path = Paths.get(uploadDir, "pret", file.getStorageKey()).toAbsolutePath().normalize();
        try {
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new PretApiException(HttpStatus.NOT_FOUND, "FILE_MISSING",
                        "Le fichier est introuvable sur le serveur.");
            }
            return new BoFileDownload(resource, file.getOriginalName(), file.getContentType());
        } catch (IOException e) {
            throw new PretApiException(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_READ_ERROR",
                    "Erreur de lecture du fichier.");
        }
    }

    // ===== INTERNAL HELPERS =====

    private void generateContractAndScheduleIfNeeded(PretDemande d) {
        if (contratRepo.findByRequestId(d.getId()).isPresent()) return;
        if (d.getInstalments() == null || d.getInstalments() <= 0) return; // Don — no repayment contract

        PretPrestationVersion version = versionRepo.findById(d.getVersionId()).orElse(null);
        LocalDate today = LocalDate.now(CASABLANCA);

        PretContrat contrat = new PretContrat();
        contrat.setContractNumber(String.format("CTR-%d-%06d", today.getYear(), d.getId()));
        contrat.setRequestId(d.getId());
        contrat.setGrantedAmount(d.getRequestedAmount() != null ? d.getRequestedAmount() : BigDecimal.ZERO);
        contrat.setInstalments(d.getInstalments());
        contrat.setRate(version != null && version.getAnnualRate() != null ? version.getAnnualRate() : BigDecimal.ZERO);
        contrat.setFees(d.getProcessingFee() != null ? d.getProcessingFee() : BigDecimal.ZERO);
        contrat.setInsurance(d.getInsuranceAmount() != null ? d.getInsuranceAmount() : BigDecimal.ZERO);
        contrat.setContribution(d.getProcessingFee() != null ? d.getProcessingFee() : BigDecimal.ZERO);
        contrat.setEffectiveDate(today);
        contrat.setStatus("ACTIF");
        PretContrat savedContrat = contratRepo.saveAndFlush(contrat);

        PretEcheancier ech = new PretEcheancier();
        ech.setContractId(savedContrat.getId());
        ech.setVersion(1);
        ech.setGeneratedDate(today);
        PretEcheancier savedEch = echeancierRepo.saveAndFlush(ech);

        boolean monthly = "PENSION".equalsIgnoreCase(d.getRepaymentMode())
                || "SALAIRE".equalsIgnoreCase(d.getRepaymentMode());
        int perYear = monthly ? 12 : 6;
        double periodRate = contrat.getRate().doubleValue() / 100.0 / perYear;
        int n = d.getInstalments();
        BigDecimal balance = contrat.getGrantedAmount();
        BigDecimal baseInstalment = d.getInstalmentAmount() != null && d.getInstalmentAmount().signum() > 0
                ? d.getInstalmentAmount()
                : balance.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);

        LocalDate requestDate = d.getSubmittedDate() != null ? d.getSubmittedDate() : today;
        LocalDate dueDate = nextDueDate(requestDate, monthly, version);
        for (int i = 1; i <= n; i++) {
            BigDecimal interest = periodRate == 0.0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : balance.multiply(BigDecimal.valueOf(periodRate), MathContext.DECIMAL64).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal = (i == n) ? balance : baseInstalment.subtract(interest).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal amt = principal.add(interest).setScale(2, RoundingMode.HALF_UP);
            balance = balance.subtract(principal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            PretEcheance line = new PretEcheance();
            line.setScheduleId(savedEch.getId());
            line.setNumber(i);
            line.setDueDate(dueDate);
            line.setAmount(amt);
            line.setPrincipal(principal);
            line.setCharges(interest);
            line.setStatus("ATTENDUE");
            echeanceRepo.save(line);

            LocalDate next = monthly ? dueDate.plusMonths(1) : dueDate.plusMonths(2);
            dueDate = next.withDayOfMonth(next.lengthOfMonth());
        }
    }

    /** RG_BiMen_01 à RG_BiMen_04 : coupure du 21 du mois + décalage n pour traitement manuel. */
    private LocalDate nextDueDate(LocalDate from, boolean monthly, PretPrestationVersion version) {
        if (monthly) {
            LocalDate next = from.plusMonths(1).withDayOfMonth(1);
            return next.withDayOfMonth(next.lengthOfMonth());
        }
        int y = from.getYear();
        int m = from.getMonthValue();
        int day = from.getDayOfMonth();
        LocalDate base;
        if (m == 1 && day <= 21) {
            base = LocalDate.of(y, 2, 1);
        } else if ((m == 1 && day >= 22) || m == 2 || (m == 3 && day <= 21)) {
            base = LocalDate.of(y, 4, 1);
        } else if ((m == 3 && day >= 22) || m == 4 || (m == 5 && day <= 21)) {
            base = LocalDate.of(y, 6, 1);
        } else if ((m == 5 && day >= 22) || m == 6 || (m == 7 && day <= 21)) {
            base = LocalDate.of(y, 8, 1);
        } else if ((m == 7 && day >= 22) || m == 8 || (m == 9 && day <= 21)) {
            base = LocalDate.of(y, 10, 1);
        } else if ((m == 9 && day >= 22) || m == 10 || (m == 11 && day <= 21)) {
            base = LocalDate.of(y, 12, 1);
        } else {
            base = LocalDate.of(y + 1, 2, 1);
        }
        int shift = 0;
        if (version != null) {
            String procMode = version.getProcessingMode() != null ? version.getProcessingMode().trim().toUpperCase(Locale.ROOT) : "MANUAL";
            if (!"AUTOMATIC".equals(procMode) && version.getPrimeFirstDueShift() != null && version.getPrimeFirstDueShift() > 0) {
                shift = version.getPrimeFirstDueShift();
            }
        }
        if (shift > 0) {
            base = base.plusMonths(shift * 2L);
        }
        return base.withDayOfMonth(base.lengthOfMonth());
    }

    @Transactional
    public BatchSendToDafResponse batchSendToDaf(BatchSendToDafRequest req, Authentication auth) {
        MyAccessResponse access = roleService.getAccessForUsername(auth.getName());
        if (!roleService.canSendToDaf(access)) {
            throw new PretApiException(HttpStatus.FORBIDDEN, "FORBIDDEN_LEVEL",
                    "Seul un Gestionnaire métier de Niveau 2 (ou un Administrateur) peut transmettre des dossiers à la DAF.");
        }
        if (req == null || req.demandeIds() == null || req.demandeIds().isEmpty()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "EMPTY_SELECTION",
                    "Veuillez sélectionner au moins un dossier à transmettre à la DAF.");
        }

        int succeeded = 0;
        List<String> errors = new ArrayList<>();
        String batchComment = !isBlank(req.comment()) ? req.comment().trim() : "Transmission groupée à la DAF (Niveau 2)";

        for (Long demandeId : req.demandeIds()) {
            if (demandeId == null) continue;
            PretDemande d = demandeRepo.findById(demandeId).orElse(null);
            if (d == null) {
                errors.add("Dossier #" + demandeId + " introuvable.");
                continue;
            }
            String ref = d.getDossierNumber() != null ? d.getDossierNumber() : ("#" + d.getId());
            try {
                assertCanAccessDemande(d, access);
                List<PretWorkflowEtape> wfSteps = workflowRepo.findByVersionIdOrderByStepOrderAscIdAsc(d.getVersionId());
                Map<String, PretWorkflowEtape> wfByCode = wfSteps.stream()
                        .collect(Collectors.toMap(w -> w.getCode().toUpperCase(Locale.ROOT), w -> w, (a, b) -> a));
                PretWorkflowEtape currentStep = wfByCode.get(d.getStatus() != null ? d.getStatus().toUpperCase(Locale.ROOT) : "");
                if (currentStep == null) {
                    errors.add(ref + " : étape de workflow introuvable.");
                    continue;
                }
                TransitionItem dafTrans = readTransitions(currentStep.getTransitionsJson()).stream()
                        .filter(t -> isDafTransmissionTransition(t, wfByCode.get(
                                t.targetStateCode() != null ? t.targetStateCode().trim().toUpperCase(Locale.ROOT) : "")))
                        .findFirst()
                        .orElse(null);
                if (dafTrans == null) {
                    errors.add(ref + " : aucune transition vers la DAF n'est disponible depuis le statut actuel (« " + d.getStatus() + " »).");
                    continue;
                }
                executeTransition(d.getId(), new ExecuteTransitionRequest(dafTrans.actionCode(), null, batchComment), auth);
                succeeded++;
            } catch (PretApiException ex) {
                errors.add(ref + " : " + ex.getMessage());
            } catch (Exception ex) {
                errors.add(ref + " : erreur lors de la transmission.");
            }
        }
        return new BatchSendToDafResponse(succeeded, errors);
    }

    @Transactional
    public BatchTransitionResponse batchTransition(BatchTransitionRequest req, Authentication auth) {
        if (req == null || req.demandeIds() == null || req.demandeIds().isEmpty()) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "EMPTY_SELECTION",
                    "Veuillez sélectionner au moins un dossier pour le traitement groupé.");
        }
        if (isBlank(req.actionCode())) {
            throw new PretApiException(HttpStatus.BAD_REQUEST, "ACTION_REQUIRED",
                    "Veuillez indiquer l’action de traitement groupé à exécuter.");
        }

        int succeeded = 0;
        List<String> errors = new ArrayList<>();
        String actionCode = req.actionCode().trim();

        for (Long demandeId : req.demandeIds()) {
            if (demandeId == null) continue;
            PretDemande d = demandeRepo.findById(demandeId).orElse(null);
            if (d == null) {
                errors.add("Dossier #" + demandeId + " introuvable.");
                continue;
            }
            String ref = d.getDossierNumber() != null ? d.getDossierNumber() : ("#" + d.getId());
            try {
                executeTransition(
                        d.getId(),
                        new ExecuteTransitionRequest(actionCode, req.reasonCode(), req.comment()),
                        auth
                );
                succeeded++;
            } catch (PretApiException ex) {
                errors.add(ref + " : " + ex.getMessage());
            } catch (Exception ex) {
                errors.add(ref + " : erreur lors du traitement groupé.");
            }
        }
        return new BatchTransitionResponse(succeeded, errors);
    }

    private void assertCanAccessDemande(PretDemande d, MyAccessResponse access) {
        if (access == null || roleService.isGlobalStructureScope(access)) return;
        PretPrestationVersion ver = versionRepo.findById(d.getVersionId()).orElse(null);
        PretPrestation pres = ver != null ? prestationRepo.findById(ver.getPrestationId()).orElse(null) : null;
        roleService.assertCanAccessStructure(access, pres != null ? pres.getStructureCode() : null, "ce dossier");
    }

    private BoDemandeListItem toListItem(
            PretDemande d,
            PretPrestationVersion ver,
            PretPrestation pres,
            Adherent adh,
            Map<String, String> structureLabels,
            MyAccessResponse access
    ) {
        List<PretWorkflowEtape> wfSteps = workflowRepo.findByVersionIdOrderByStepOrderAscIdAsc(d.getVersionId());
        Map<String, PretWorkflowEtape> wfByCode = wfSteps.stream()
                .collect(Collectors.toMap(w -> w.getCode().toUpperCase(Locale.ROOT), w -> w, (a, b) -> a));
        PretWorkflowEtape wf = d.getStatus() != null ? wfByCode.get(d.getStatus().toUpperCase(Locale.ROOT)) : null;

        String memberName = adh != null ? buildAdherentName(adh) : "Adhérent #" + d.getMemberId();
        String memberGrade = d.getGradeSnapshot() != null
                ? (d.getGradeSnapshot() >= 12 ? "HE" : "Échelle " + d.getGradeSnapshot())
                : (adh != null && adh.getEchelle() != null ? "Échelle " + adh.getEchelle() : "—");

        boolean isDesiste = "DESISTE".equalsIgnoreCase(d.getStatus());
        String boLabel = wf != null && !isBlank(wf.getBackofficeLabel()) && !"DESISTE".equalsIgnoreCase(wf.getBackofficeLabel().trim())
                ? wf.getBackofficeLabel()
                : (isDesiste ? "Désisté" : d.getStatus());
        String foLabel = wf != null && !isBlank(wf.getFrontofficeLabel()) && !"DESISTE".equalsIgnoreCase(wf.getFrontofficeLabel().trim())
                ? wf.getFrontofficeLabel()
                : (isDesiste ? "Désisté" : d.getStatus());
        String respRole = wf != null ? wf.getResponsibleRole() : (isDesiste ? "ADHERENT" : "CASE_MANAGER");
        String badgeKind = wf != null ? wf.getBadgeKind() : (isDesiste ? "danger" : "neutral");
        boolean isFinal = isDesiste || (wf != null && wf.isFinalState());

        String structCode = pres != null && !isBlank(pres.getStructureCode())
                ? pres.getStructureCode().trim().toUpperCase(Locale.ROOT)
                : null;
        String structLabel = structCode != null && structureLabels != null
                ? structureLabels.getOrDefault(structCode, structCode)
                : structCode;

        boolean canSendDaf = false;
        List<BoBatchActionOption> availableActions = List.of();
        if (!isFinal && wf != null && access != null) {
            List<TransitionItem> transitions = readTransitions(wf.getTransitionsJson());
            if (roleService.canSendToDaf(access)) {
                canSendDaf = transitions.stream()
                        .anyMatch(t -> isDafTransmissionTransition(t, wfByCode.get(
                                t.targetStateCode() != null ? t.targetStateCode().trim().toUpperCase(Locale.ROOT) : "")));
            }
            availableActions = transitions.stream()
                    .filter(t -> {
                        PretWorkflowEtape target = wfByCode.get(
                                t.targetStateCode() != null ? t.targetStateCode().trim().toUpperCase(Locale.ROOT) : "");
                        return hasTransitionPermission(access, t, target);
                    })
                    .map(t -> {
                        PretWorkflowEtape target = wfByCode.get(
                                t.targetStateCode() != null ? t.targetStateCode().trim().toUpperCase(Locale.ROOT) : "");
                        return new BoBatchActionOption(
                                t.actionCode(),
                                t.actionLabel(),
                                t.targetStateCode(),
                                target != null ? target.getBackofficeLabel() : t.targetStateCode(),
                                t.requiresReason(),
                                t.requiresComment()
                        );
                    })
                    .toList();
        }

        return new BoDemandeListItem(
                d.getId(),
                d.getDossierNumber() != null ? d.getDossierNumber() : "DOS-" + d.getId(),
                d.getVersionId(),
                pres != null ? pres.getId() : null,
                pres != null ? pres.getCode() : null,
                pres != null ? pres.getLabel() : "Prestation",
                ver != null ? ver.getCampaignTitle() : null,
                ver != null && ver.getNature() != null ? ver.getNature() : "PRET",
                d.getMemberId(),
                d.getMatricule() != null ? d.getMatricule() : (adh != null ? adh.getMatricule() : null),
                memberName,
                memberGrade,
                d.getRequestedAmount(),
                d.getInstalments(),
                d.getInstalmentAmount(),
                d.getNetDisbursed(),
                d.getStatus(),
                boLabel,
                foLabel,
                respRole,
                badgeKind,
                isFinal,
                d.getSubmittedDate(),
                d.getUpdatedAtUtc(),
                structCode,
                structLabel,
                canSendDaf,
                availableActions
        );
    }

    private BoDemandeDetail buildDetail(PretDemande d, MyAccessResponse access) {
        PretPrestationVersion ver = versionRepo.findById(d.getVersionId()).orElse(null);
        PretPrestation pres = ver != null ? prestationRepo.findById(ver.getPrestationId()).orElse(null) : null;
        Adherent adh = adherentRepo.findById(d.getMemberId()).orElse(null);

        BoDemandeListItem summary = toListItem(d, ver, pres, adh, referentielService.getStructureLabelMap(), access);
        List<PretWorkflowEtape> wfSteps = workflowRepo.findByVersionIdOrderByStepOrderAscIdAsc(d.getVersionId());
        Map<String, PretWorkflowEtape> wfByCode = wfSteps.stream()
                .collect(Collectors.toMap(w -> w.getCode().toUpperCase(Locale.ROOT), w -> w, (a, b) -> a));

        PretWorkflowEtape currentWf = wfByCode.get(d.getStatus().toUpperCase(Locale.ROOT));
        List<BoAvailableTransition> transitions = currentWf == null ? List.of() :
                readTransitions(currentWf.getTransitionsJson()).stream()
                        .map(t -> {
                            PretWorkflowEtape target = wfByCode.get(t.targetStateCode().toUpperCase(Locale.ROOT));
                            return new BoAvailableTransition(
                                    t.actionCode(),
                                    t.actionLabel(),
                                    t.targetStateCode(),
                                    target != null ? target.getBackofficeLabel() : t.targetStateCode(),
                                    t.requiredPermission(),
                                    t.requiresReason(),
                                    t.requiresComment(),
                                    hasTransitionPermission(access, t, target)
                            );
                        }).toList();

        List<BoDemandeDocument> docs = demandeDocRepo.findByRequestIdOrderByIdAsc(d.getId()).stream()
                .map(dd -> {
                    List<PretDocumentVersion> vers = docVersionRepo
                            .findByRequestDocumentIdOrderByVersionNumberDesc(dd.getId());
                    PretDocumentVersion latest = vers.isEmpty() ? null : vers.get(0);
                    PretFichierStocke file = latest != null ? fileRepo.findById(latest.getFileId()).orElse(null) : null;
                    return new BoDemandeDocument(
                            dd.getId(), dd.getRequiredDocumentId(), dd.getNature(), dd.isMandatory(),
                            latest != null ? latest.getFileId() : null,
                            file != null ? file.getOriginalName() : null,
                            latest != null ? latest.getVersionNumber() : null,
                            latest != null ? latest.getStatus() : null,
                            latest != null ? latest.getUploadedAtUtc() : null
                    );
                }).toList();

        List<BoDemandeConsent> consents = consentRepo.findByRequestIdOrderByIdAsc(d.getId()).stream()
                .map(c -> new BoDemandeConsent(c.getId(), c.getConsentType(), c.isAccepted(), c.getConsentText(), c.getAcceptedAtUtc()))
                .toList();

        Map<Long, String> ruleLabels = ruleRepo.findByVersionIdOrderByDisplayOrderAscIdAsc(d.getVersionId()).stream()
                .collect(Collectors.toMap(PretRegleEligibilite::getId, PretRegleEligibilite::getLabel, (a, b) -> a));

        List<BoDemandeRuleEval> evals = evalRepo.findByRequestIdOrderByIdAsc(d.getId()).stream()
                .map(e -> new BoDemandeRuleEval(
                        e.getId(),
                        e.getRuleId(),
                        e.getRuleId() != null ? ruleLabels.getOrDefault(e.getRuleId(), "Règle #" + e.getRuleId()) : "Règle archivée",
                        e.getResult(),
                        e.getExaminedValue(),
                        e.getComment()
                )).toList();

        List<BoDemandeHistory> history = historyRepo.findByRequestIdOrderByActionAtUtcDescIdDesc(d.getId()).stream()
                .map(h -> {
                    String newStatusUpper = h.getNewStatus() != null ? h.getNewStatus().toUpperCase(Locale.ROOT) : "";
                    PretWorkflowEtape st = wfByCode.get(newStatusUpper);
                    String label = st != null
                            ? st.getBackofficeLabel()
                            : ("DESISTE".equals(newStatusUpper) ? "Désisté" : h.getNewStatus());
                    return new BoDemandeHistory(
                            h.getId(), h.getPreviousStatus(), h.getNewStatus(),
                            label,
                            h.getActorName(), h.getActorRole(), h.getComment(), h.getActionAtUtc()
                    );
                }).toList();

        BoContract contractDto = contratRepo.findByRequestId(d.getId())
                .map(c -> {
                    List<BoScheduleLine> lines = echeancierRepo
                            .findFirstByContractIdOrderByVersionDesc(c.getId())
                            .map(ech -> {
                                List<PretEcheance> rawLines = echeanceRepo.findByScheduleIdOrderByNumberAsc(ech.getId());
                                List<BoScheduleLine> built = new ArrayList<>(rawLines.size());
                                BigDecimal rem = c.getGrantedAmount() != null
                                        ? c.getGrantedAmount().setScale(2, RoundingMode.HALF_UP)
                                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                                for (PretEcheance l : rawLines) {
                                    BigDecimal remBefore = rem;
                                    BigDecimal princ = l.getPrincipal() != null ? l.getPrincipal() : BigDecimal.ZERO;
                                    rem = rem.subtract(princ).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
                                    built.add(new BoScheduleLine(
                                            l.getNumber(), l.getDueDate(), l.getAmount(),
                                            l.getPrincipal(), l.getCharges(), l.getStatus(), remBefore
                                    ));
                                }
                                return built;
                            })
                            .orElse(List.of());
                    return new BoContract(
                            c.getId(), c.getContractNumber(), c.getGrantedAmount(), c.getInstalments(),
                            c.getRate(), c.getFees(), c.getInsurance(), c.getContribution(),
                            c.getEffectiveDate(), c.getStatus(), lines
                    );
                }).orElse(null);

        List<BoScheduleLine> previewSchedule = contractDto != null
                ? List.of()
                : buildPreviewSchedule(d, ver);

        PretDemandeAdherentSnapshot adhSnap = adherentSnapshotRepo.findByRequestId(d.getId()).orElse(null);

        String population = "ACTIVE";
        if (adhSnap != null && !isBlank(adhSnap.getPopulation())) {
            population = adhSnap.getPopulation().trim().toUpperCase(Locale.ROOT);
        } else if (adh != null) {
            boolean retiredByPos = adh.getPosition() != null && adh.getPosition().getType() != null
                    && adh.getPosition().getType().toUpperCase(Locale.ROOT).contains("RET");
            boolean retiredByCat = adh.getCategorie_position() != null
                    && adh.getCategorie_position().toUpperCase(Locale.ROOT).contains("RET");
            boolean retiredByPension = (adh.getPension() != null && !adh.getPension().isBlank())
                    || (adh.getDate_retraite() != null && !adh.getDate_retraite().isAfter(LocalDate.now(CASABLANCA)));
            if (retiredByPos || retiredByCat || retiredByPension) {
                population = "RETIRED";
            }
        }

        // Build ordered workflow progress stages for the visual progress bar
        Set<String> visitedCodes = new HashSet<>();
        for (BoDemandeHistory h : history) {
            if (h.newStatus() != null && !h.newStatus().isBlank()) {
                visitedCodes.add(h.newStatus().toUpperCase(Locale.ROOT));
            }
            if (h.previousStatus() != null && !h.previousStatus().isBlank()) {
                visitedCodes.add(h.previousStatus().toUpperCase(Locale.ROOT));
            }
        }
        String currentUpper = d.getStatus() != null ? d.getStatus().toUpperCase(Locale.ROOT) : "";
        boolean isTerminalException = "DESISTE".equals(currentUpper)
                || "REJETE".equals(currentUpper)
                || "REJETE_METIER".equals(currentUpper);
        final String pop = population;

        List<BoWorkflowStage> workflowStages = new ArrayList<>(
                wfSteps.stream()
                        .filter(w -> {
                            String cond = w.getCondition() != null ? w.getCondition().toUpperCase(Locale.ROOT) : "ALL";
                            if ("RETIRED".equals(cond) && !"RETIRED".equals(pop)) return false;
                            if ("ACTIVE".equals(cond) && !"ACTIVE".equals(pop)) return false;
                            String codeU = w.getCode().toUpperCase(Locale.ROOT);
                            if (isTerminalException) {
                                // Show only stages actually reached + the current terminal exception stage
                                return codeU.equals(currentUpper) || visitedCodes.contains(codeU);
                            }
                            // Hide exception/branch states (warning/danger) unless currently active or visited
                            String bk = w.getBadgeKind() != null ? w.getBadgeKind().toLowerCase(Locale.ROOT) : "neutral";
                            boolean isBranch = "danger".equals(bk) || "warning".equals(bk) || "RESCAN".equals(codeU);
                            return !isBranch || codeU.equals(currentUpper) || visitedCodes.contains(codeU);
                        })
                        .map(w -> {
                            String codeU = w.getCode().toUpperCase(Locale.ROOT);
                            String prog;
                            if (codeU.equals(currentUpper)) {
                                prog = "CURRENT";
                            } else if (visitedCodes.contains(codeU)) {
                                prog = "DONE";
                            } else {
                                prog = "UPCOMING";
                            }
                            return new BoWorkflowStage(
                                    w.getCode(),
                                    w.getBackofficeLabel(),
                                    w.getResponsibleRole(),
                                    w.getStepOrder(),
                                    w.getCondition(),
                                    w.getBadgeKind(),
                                    w.isInitialState(),
                                    w.isFinalState(),
                                    prog
                            );
                        }).toList()
        );

        // If member withdrew (DESISTE) on a prestation whose workflow has no explicit DESISTE step, append it as current final stage
        if ("DESISTE".equals(currentUpper) && workflowStages.stream().noneMatch(st -> "DESISTE".equalsIgnoreCase(st.code()))) {
            int nextOrder = workflowStages.stream()
                    .map(BoWorkflowStage::stepOrder)
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(0) + 1;
            workflowStages.add(new BoWorkflowStage(
                    "DESISTE",
                    "Désisté",
                    "ADHERENT",
                    nextOrder,
                    "ALL",
                    "danger",
                    false,
                    true,
                    "CURRENT"
            ));
        }

        String notaryRibPhase = resolveEffectiveNotaryPhase(ver);
        boolean canEditNotaryRib = !summary.finalState() && canManageNotaryRib(access);

        return new BoDemandeDetail(
                summary,
                adhSnap != null && !isBlank(adhSnap.getEmail()) ? adhSnap.getEmail() : (adh != null ? adh.getEmail() : null),
                adhSnap != null && !isBlank(adhSnap.getGsm()) ? adhSnap.getGsm() : (adh != null ? adh.getGsm() : null),
                adhSnap != null && !isBlank(adhSnap.getCin()) ? adhSnap.getCin() : (adh != null ? adh.getCin() : null),
                adhSnap != null && !isBlank(adhSnap.getDirection()) ? adhSnap.getDirection() : (adh != null ? adh.getDirection() : null),
                population,
                adhSnap != null && !isBlank(adhSnap.getRib()) ? adhSnap.getRib() : d.getRibSnapshot(),
                adhSnap != null && adhSnap.getGradeNum() != null ? adhSnap.getGradeNum() : d.getGradeSnapshot(),
                d.getRepaymentMode(),
                d.getPurpose(),
                d.getNotarySurname(),
                d.getNotaryGivenName(),
                d.getNotaryEmail(),
                d.getNotaryPhone(),
                d.getNotaryAddress(),
                d.getNotaryRib(),
                d.getProcessingFee(),
                d.getInsuranceAmount(),
                d.getStartDate(),
                d.getEndDate(),
                d.getLastMessage(),
                readStringMap(d.getCustomParametersJson()),
                docs,
                consents,
                evals,
                history,
                transitions,
                workflowStages,
                contractDto,
                previewSchedule,
                notaryRibPhase,
                canEditNotaryRib
        );
    }

    private List<BoScheduleLine> buildPreviewSchedule(PretDemande d, PretPrestationVersion version) {
        if (d.getInstalments() == null || d.getInstalments() <= 0) return List.of();
        BigDecimal grantedAmount = d.getRequestedAmount() != null
                ? d.getRequestedAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        if (grantedAmount.signum() <= 0) return List.of();

        int n = d.getInstalments();
        boolean monthly = "PENSION".equalsIgnoreCase(d.getRepaymentMode())
                || "SALAIRE".equalsIgnoreCase(d.getRepaymentMode());
        int perYear = monthly ? 12 : 6;
        BigDecimal annualRate = version != null && version.getAnnualRate() != null
                ? version.getAnnualRate()
                : BigDecimal.ZERO;
        double periodRate = annualRate.doubleValue() / 100.0 / perYear;

        BigDecimal baseInstalment;
        if (d.getInstalmentAmount() != null && d.getInstalmentAmount().signum() > 0) {
            baseInstalment = d.getInstalmentAmount().setScale(2, RoundingMode.HALF_UP);
        } else if (periodRate == 0.0) {
            baseInstalment = grantedAmount.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
        } else {
            double factor = Math.pow(1.0 + periodRate, n);
            double raw = grantedAmount.doubleValue() * (periodRate * factor) / (factor - 1.0);
            baseInstalment = BigDecimal.valueOf(raw).setScale(2, RoundingMode.HALF_UP);
        }

        LocalDate dueDate = d.getStartDate() != null
                ? d.getStartDate()
                : nextDueDate(d.getSubmittedDate() != null ? d.getSubmittedDate() : LocalDate.now(CASABLANCA), monthly, version);

        List<BoScheduleLine> lines = new ArrayList<>(n);
        BigDecimal balance = grantedAmount;
        for (int i = 1; i <= n; i++) {
            BigDecimal interest = periodRate == 0.0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : balance.multiply(BigDecimal.valueOf(periodRate), MathContext.DECIMAL64).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal;
            BigDecimal lineAmt;
            if (i == n) {
                principal = balance;
                lineAmt = principal.add(interest).setScale(2, RoundingMode.HALF_UP);
            } else {
                lineAmt = baseInstalment;
                principal = lineAmt.subtract(interest).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal remainingBeforeInstalment = balance.setScale(2, RoundingMode.HALF_UP);
            balance = balance.subtract(principal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            lines.add(new BoScheduleLine(i, dueDate, lineAmt, principal, interest, "PRÉVISIONNELLE", remainingBeforeInstalment));
            LocalDate next = monthly ? dueDate.plusMonths(1) : dueDate.plusMonths(2);
            dueDate = next.withDayOfMonth(next.lengthOfMonth());
        }
        return lines;
    }

    private boolean isDafTransmissionTransition(TransitionItem transition, PretWorkflowEtape targetStep) {
        if (transition == null) return false;
        String req = transition.requiredPermission() != null ? transition.requiredPermission().trim().toLowerCase(Locale.ROOT) : "";
        String actionU = transition.actionCode() != null ? transition.actionCode().trim().toUpperCase(Locale.ROOT) : "";
        String targetU = transition.targetStateCode() != null ? transition.targetStateCode().trim().toUpperCase(Locale.ROOT) : "";
        if (req.startsWith("finance:") || req.startsWith("transfers:") || actionU.contains("RETOUR")) {
            return false;
        }
        if ("business:send_daf".equals(req)) return true;
        if (targetU.contains("ENVOI_DAF") || actionU.contains("ENVOYER_DAF") || actionU.contains("RENVOYER_DAF")) {
            return true;
        }
        if (targetStep != null && "DAF_VALIDATOR".equalsIgnoreCase(targetStep.getResponsibleRole())
                && !targetU.equals("VISE") && !targetU.equals("VIRE")) {
            return true;
        }
        return false;
    }

    private boolean hasTransitionPermission(MyAccessResponse access, TransitionItem transition, PretWorkflowEtape targetStep) {
        if (access == null || transition == null) return false;
        if (roleService.isAdmin(access)) return true;
        if (isDafTransmissionTransition(transition, targetStep)) {
            return roleService.canSendToDaf(access);
        }
        return hasTransitionPermission(access, transition.requiredPermission());
    }

    private boolean hasTransitionPermission(MyAccessResponse access, String required) {
        if (access == null) return false;
        if (access.profil() == Profil.ADMIN) return true;
        if (isBlank(required)) return true;
        List<String> perms = access.permissions() != null ? access.permissions() : List.of();
        if (perms.contains(required)) return true;
        // Friendly aliases for seeded transitions
        if ("business:review".equalsIgnoreCase(required) && perms.contains("requests:review")) return true;
        if (required.toLowerCase(Locale.ROOT).startsWith("cmr:") && perms.contains("cmr:write")) return true;
        if ("finance:return".equalsIgnoreCase(required) && perms.contains("finance:approve")) return true;
        return false;
    }

    private List<TransitionItem> readTransitions(String json) {
        if (isBlank(json)) return List.of();
        try {
            List<TransitionItem> list = mapper.readValue(json, new TypeReference<>() {});
            return list != null ? list : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> exportDemandes(
            String search,
            String status,
            Long prestationId,
            Integer year,
            Authentication auth
    ) {
        MyAccessResponse access = auth != null ? roleService.getAccessForUsername(auth.getName()) : null;
        List<PretDemande> all = demandeRepo.findAllByOrderByIdDesc();
        String q = search != null ? search.trim().toLowerCase(Locale.ROOT) : "";
        String stFilter = status != null && !"all".equalsIgnoreCase(status) ? status.trim().toUpperCase(Locale.ROOT) : "";

        Map<Long, PretPrestationVersion> versions = versionRepo.findAll().stream()
                .collect(Collectors.toMap(PretPrestationVersion::getId, v -> v));
        Map<Long, PretPrestation> prestations = prestationRepo.findAll().stream()
                .collect(Collectors.toMap(PretPrestation::getId, p -> p));
        Map<Long, Adherent> adherents = adherentRepo.findAll().stream()
                .collect(Collectors.toMap(Adherent::getId, a -> a));
        Map<String, String> structureLabels = referentielService.getStructureLabelMap();
        Map<Long, PretContrat> contratsByDemande = contratRepo.findAll().stream()
                .filter(c -> c.getRequestId() != null)
                .collect(Collectors.toMap(PretContrat::getRequestId, c -> c, (a, b) -> b));
        Map<Long, PretDemandeAdherentSnapshot> snapshotsByDemande = adherentSnapshotRepo.findAll().stream()
                .filter(s -> s.getRequestId() != null)
                .collect(Collectors.toMap(PretDemandeAdherentSnapshot::getRequestId, s -> s, (a, b) -> b));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (PretDemande d : all) {
            if (!stFilter.isEmpty() && !stFilter.equalsIgnoreCase(d.getStatus())) {
                continue;
            }
            PretPrestationVersion ver = versions.get(d.getVersionId());
            PretPrestation pres = ver != null ? prestations.get(ver.getPrestationId()) : null;
            if (access != null && !roleService.canAccessStructure(access, pres != null ? pres.getStructureCode() : null)) {
                continue;
            }
            if (prestationId != null && (pres == null || !prestationId.equals(pres.getId()))) {
                continue;
            }
            if (year != null) {
                Integer dYear = resolveDemandeYear(d, ver);
                if (dYear == null || !year.equals(dYear)) {
                    continue;
                }
            }
            Adherent adh = adherents.get(d.getMemberId());
            BoDemandeListItem item = toListItem(d, ver, pres, adh, structureLabels, access);

            if (!q.isEmpty()) {
                boolean matches = contains(item.dossierNumber(), q)
                        || contains(item.memberName(), q)
                        || contains(item.memberMatricule() != null ? String.valueOf(item.memberMatricule()) : null, q)
                        || contains(item.prestationLabel(), q)
                        || contains(item.prestationCode(), q);
                if (!matches) continue;
            }

            PretDemandeAdherentSnapshot tableSnap = snapshotsByDemande.get(d.getId());
            Map<String, Object> snap = tableSnap != null
                    ? snapshotToMap(tableSnap)
                    : readObjectMap(d.getMemberSnapshotJson());
            PretContrat contrat = contratsByDemande.get(d.getId());
            Map<String, String> customParams = readStringMap(d.getCustomParametersJson());
            List<PretDemandeDocument> docs = demandeDocRepo.findByRequestIdOrderByIdAsc(d.getId());
            String docSummary = docs.stream()
                    .map(doc -> {
                        List<PretDocumentVersion> vers = docVersionRepo.findByRequestDocumentIdOrderByVersionNumberDesc(doc.getId());
                        String fname = "";
                        if (!vers.isEmpty() && vers.get(0).getFileId() != null) {
                            fname = fileRepo.findById(vers.get(0).getFileId())
                                    .map(PretFichierStocke::getOriginalName)
                                    .orElse("");
                        }
                        return fname.isEmpty() ? doc.getNature() : doc.getNature() + " (" + fname + ")";
                    })
                    .collect(Collectors.joining(" ; "));

            String customParamsSummary = customParams.entrySet().stream()
                    .filter(e -> !isBlank(e.getValue()))
                    .map(e -> e.getKey() + " : " + e.getValue())
                    .collect(Collectors.joining(" ; "));

            Map<String, Object> row = new LinkedHashMap<>();
            // 1. Dossier & Workflow
            row.put("N° Dossier", item.dossierNumber());
            row.put("Structure métier", item.structureLabel() != null ? item.structureLabel() : "");
            row.put("Prestation", item.prestationLabel());
            row.put("Code Prestation", item.prestationCode());
            row.put("Campagne", item.campaignTitle() != null ? item.campaignTitle() : "");
            row.put("Nature", ver != null && ver.getNature() != null ? ver.getNature() : "");
            row.put("Statut Back-Office", item.backofficeLabel());
            row.put("Statut Adhérent", item.frontofficeLabel());
            row.put("Date création", d.getCreatedDate() != null ? d.getCreatedDate().toString() : "");
            row.put("Date soumission", d.getSubmittedDate() != null ? d.getSubmittedDate().toString() : "");
            row.put("Date désistement", d.getWithdrawnDate() != null ? d.getWithdrawnDate().toString() : "");
            row.put("Dernier message", d.getLastMessage() != null ? d.getLastMessage() : "");
            row.put("N° Contrat", contrat != null && contrat.getContractNumber() != null ? contrat.getContractNumber() : "");
            row.put("Statut Contrat", contrat != null && contrat.getStatus() != null ? contrat.getStatus() : "");

            // 2. Données financières
            row.put("Montant demandé (DH)", d.getRequestedAmount() != null ? d.getRequestedAmount() : "");
            row.put("Net à virer (DH)", d.getNetDisbursed() != null ? d.getNetDisbursed() : "");
            row.put("Montant échéance (DH)", d.getInstalmentAmount() != null ? d.getInstalmentAmount() : "");
            row.put("Nombre d'échéances", d.getInstalments() != null ? d.getInstalments() : "");
            row.put("Durée (ans)", d.getDurationYears() != null ? d.getDurationYears() : "");
            row.put("Mode de remboursement", d.getRepaymentMode() != null ? d.getRepaymentMode() : "");
            row.put("Frais de dossier (DH)", d.getProcessingFee() != null ? d.getProcessingFee() : 0);
            row.put("Assurance (DH)", d.getInsuranceAmount() != null ? d.getInsuranceAmount() : 0);
            row.put("Date début", d.getStartDate() != null ? d.getStartDate().toString() : "");
            row.put("Date fin", d.getEndDate() != null ? d.getEndDate().toString() : "");

            // 3. Adhérent (snapshot au moment de la création de la demande, avec fallback)
            row.put("Matricule (PPR)", snapVal(snap, "matricule",
                    d.getMatricule() != null ? d.getMatricule() : (adh != null ? adh.getMatricule() : "")));
            row.put("Nom (à la demande)", snapVal(snap, "nom", adh != null ? adh.getNom_adherent() : ""));
            row.put("Prénom (à la demande)", snapVal(snap, "prenom", adh != null ? adh.getPrenom_adherent() : ""));
            row.put("Nom complet (à la demande)", snapVal(snap, "nomComplet", item.memberName()));
            row.put("CIN (à la demande)", snapVal(snap, "cin", adh != null ? adh.getCin() : ""));
            row.put("Statut adhérent (à la demande)", snapVal(snap, "statutAdministratif",
                    adh != null && adh.getDate_retraite() != null ? "Retraité" : "Actif"));
            row.put("Échelle (à la demande)", snapVal(snap, "echelle",
                    d.getGradeSnapshot() != null ? d.getGradeSnapshot() : (adh != null ? adh.getEchelle() : "")));
            row.put("Échelon (à la demande)", snapVal(snap, "echelon", adh != null ? adh.getEchelon() : ""));
            row.put("RIB (capture dossier)", snapVal(snap, "rib",
                    !isBlank(d.getRibSnapshot()) ? d.getRibSnapshot() : (adh != null ? adh.getRib() : "")));
            row.put("E-mail (à la demande)", snapVal(snap, "email", adh != null ? adh.getEmail() : ""));
            row.put("Téléphone GSM (à la demande)", snapVal(snap, "gsm", adh != null ? adh.getGsm() : ""));
            row.put("Adresse (à la demande)", snapVal(snap, "adresse", adh != null ? adh.getAdresse() : ""));
            row.put("Direction (à la demande)", snapVal(snap, "direction", adh != null ? adh.getDirection() : ""));
            row.put("Service (à la demande)", snapVal(snap, "service", adh != null ? adh.getService() : ""));
            row.put("Fonction (à la demande)", snapVal(snap, "fonction", adh != null ? adh.getFonction() : ""));
            row.put("Situation familiale (à la demande)", snapVal(snap, "situationFamille", adh != null ? adh.getSituation_famille() : ""));
            row.put("Date de naissance", snapVal(snap, "dateNaissance", adh != null && adh.getDate_naissance() != null ? adh.getDate_naissance().toString() : ""));
            row.put("Date de recrutement", snapVal(snap, "dateRecrutement", adh != null && adh.getDate_recrutement() != null ? adh.getDate_recrutement().toString() : ""));
            row.put("Date de retraite", snapVal(snap, "dateRetraite", adh != null && adh.getDate_retraite() != null ? adh.getDate_retraite().toString() : ""));
            row.put("Quotité cessible (à la demande)", snapVal(snap, "quotiteCessible", ""));

            // 4. Motif, Notaire, Pièces & Paramètres saisis
            row.put("Motif / Objet", d.getPurpose() != null ? d.getPurpose() : "");
            row.put("Notaire — Nom", d.getNotarySurname() != null ? d.getNotarySurname() : "");
            row.put("Notaire — Prénom", d.getNotaryGivenName() != null ? d.getNotaryGivenName() : "");
            row.put("Notaire — Téléphone", d.getNotaryPhone() != null ? d.getNotaryPhone() : "");
            row.put("Notaire — E-mail", d.getNotaryEmail() != null ? d.getNotaryEmail() : "");
            row.put("Notaire — Adresse", d.getNotaryAddress() != null ? d.getNotaryAddress() : "");
            row.put("Notaire — RIB", d.getNotaryRib() != null ? d.getNotaryRib() : "");
            row.put("Pièces justificatives", docSummary);
            row.put("Paramètres saisis", customParamsSummary);

            rows.add(row);
        }
        return rows;
    }

    private static Map<String, Object> snapshotToMap(PretDemandeAdherentSnapshot s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("matricule", s.getMatricule());
        m.put("nom", s.getNom());
        m.put("prenom", s.getPrenom());
        m.put("nomComplet", s.getNomComplet());
        m.put("cin", s.getCin());
        m.put("population", s.getPopulation());
        m.put("statutAdministratif", s.getStatutAdministratif());
        m.put("echelle", s.getGradeNum() != null ? s.getGradeNum() : s.getEchelle());
        m.put("echelon", s.getEchelon());
        m.put("rib", s.getRib());
        m.put("email", s.getEmail());
        m.put("gsm", s.getGsm());
        m.put("adresse", s.getAdresse());
        m.put("direction", s.getDirection());
        m.put("service", s.getService());
        m.put("fonction", s.getFonction());
        m.put("situationFamille", s.getSituationFamille());
        m.put("genre", s.getGenre());
        m.put("dateNaissance", s.getDateNaissance() != null ? s.getDateNaissance().toString() : null);
        m.put("dateRecrutement", s.getDateRecrutement() != null ? s.getDateRecrutement().toString() : null);
        m.put("dateRetraite", s.getDateRetraite() != null ? s.getDateRetraite().toString() : null);
        m.put("dateAdhesion", s.getDateAdhesion() != null ? s.getDateAdhesion().toString() : null);
        m.put("quotiteCessible", s.getQuotiteCessible());
        return m;
    }

    private Map<String, Object> readObjectMap(String json) {
        if (isBlank(json)) return Map.of();
        try {
            Map<String, Object> m = mapper.readValue(json, new TypeReference<>() {});
            return m != null ? m : Map.of();
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static Object snapVal(Map<String, Object> snap, String key, Object fallback) {
        if (snap != null && snap.containsKey(key) && snap.get(key) != null && !String.valueOf(snap.get(key)).isBlank()) {
            return snap.get(key);
        }
        return fallback != null ? fallback : "";
    }

    private Map<String, String> readStringMap(String json) {
        if (isBlank(json)) return Map.of();
        try {
            Map<String, String> m = mapper.readValue(json, new TypeReference<>() {});
            return m != null ? m : Map.of();
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static String buildAdherentName(Adherent a) {
        if (!isBlank(a.getNom_prenom_adherent())) return a.getNom_prenom_adherent().trim();
        String p = a.getPrenom_adherent() != null ? a.getPrenom_adherent().trim() : "";
        String n = a.getNom_adherent() != null ? a.getNom_adherent().trim() : "";
        String combined = (p + " " + n).trim();
        return combined.isEmpty() ? "Adhérent #" + a.getMatricule() : combined;
    }

    private static String buildComment(String actionLabel, String reasonCode, String comment) {
        List<String> parts = new ArrayList<>();
        if (!isBlank(reasonCode)) parts.add("Motif : " + reasonCode.trim());
        if (!isBlank(comment)) parts.add(comment.trim());
        return parts.isEmpty() ? actionLabel : String.join(" — ", parts);
    }

    private static boolean contains(String haystack, String needle) {
        return haystack != null && haystack.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
}
