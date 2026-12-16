package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.*;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestationVersion;
import ma.gov.finances.fos.backendprestation.pret.model.PretReferentiel;
import ma.gov.finances.fos.backendprestation.pret.model.PretTypePrestation;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationVersionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretReferentielRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretTypePrestationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Idempotent database seeder for « Prêt affecté » (CIR 12/2026 — FOS-MEF).
 * Populates:
 *  - Type de prestation : PRET_AFFECTE_TYPE (with complete 8-section templateConfigJson)
 *  - Prestation         : PRET_AFFECTE + Version 2026.1 (PUBLIEE) across all 8 normalized child tables
 *
 * Strictly non-destructive: skips creation if codes already exist and never modifies user-created data.
 */
@Component
@Order(30)
public class PretAffecteSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PretAffecteSeeder.class);

    public static final String TYPE_CODE = "PRET_AFFECTE_TYPE";
    public static final String PRESTATION_CODE = "PRET_AFFECTE";
    public static final String VERSION_NUMBER = "2026.1";

    private final PretTypePrestationRepository typeRepository;
    private final PretPrestationRepository prestationRepository;
    private final PretPrestationVersionRepository versionRepository;
    private final PretReferentielRepository referentielRepository;
    private final PretParametricConfigHelper configHelper;

    public PretAffecteSeeder(
            PretTypePrestationRepository typeRepository,
            PretPrestationRepository prestationRepository,
            PretPrestationVersionRepository versionRepository,
            PretReferentielRepository referentielRepository,
            PretParametricConfigHelper configHelper
    ) {
        this.typeRepository = typeRepository;
        this.prestationRepository = prestationRepository;
        this.versionRepository = versionRepository;
        this.referentielRepository = referentielRepository;
        this.configHelper = configHelper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureMaxAge73Referentiel();

        ParametricConfigDto config = buildPretAffecteConfig();

        PretTypePrestation type = typeRepository.findByCodeIgnoreCase(TYPE_CODE).orElseGet(() -> {
            PretTypePrestation t = new PretTypePrestation();
            t.setCode(TYPE_CODE);
            t.setLabel("Prêt affecté (Circuit complet Métier + CMR + DAF)");
            t.setLabelAr("السلف الاجتماعي المخصص");
            t.setDescription("Modèle complet pour les prêts sociaux affectés sans intérêt avec validation métier, confirmation CMR pour les retraités et visa financier DAF.");
            t.setIcon("wallet");
            t.setTemplateConfigJson(configHelper.writeTemplateConfig(config));
            t.setArchived(false);
            t.setPreviouslyUsed(true);
            PretTypePrestation saved = typeRepository.saveAndFlush(t);
            log.info("[PretAffecteSeeder] Type de prestation '{}' créé (id={}).", TYPE_CODE, saved.getId());
            return saved;
        });

        if (prestationRepository.existsByCodeIgnoreCase(PRESTATION_CODE)) {
            log.debug("[PretAffecteSeeder] Prestation '{}' déjà présente — aucune modification.", PRESTATION_CODE);
            return;
        }

        PretPrestation prestation = new PretPrestation();
        prestation.setTypeId(type.getId());
        prestation.setCode(PRESTATION_CODE);
        prestation.setLabel("Prêt affecté");
        prestation.setLabelAr("السلف الاجتماعي المخصص");
        prestation.setTagline("Prêt sans intérêt de 20 000 à 50 000 DH remboursable jusqu’à 3 ans");
        prestation.setTaglineAr("سلف بدون فائدة من 20000 إلى 50000 درهم قابل للتسديد على مدى 3 سنوات");
        prestation.setDescription(config.description());
        prestation.setDescriptionAr(config.descriptionAr());
        prestation.setIcon("wallet");
        prestation.setColor("pink");
        prestation.setBadge("Taux 0 % · 2026");
        prestation.setBadgeAr("نسبة 0% · 2026");
        prestation.setDisplayOrder(1);
        prestation.setActive(true);
        prestation.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestation savedPrestation = prestationRepository.saveAndFlush(prestation);

        PretPrestationVersion version = new PretPrestationVersion();
        version.setPrestationId(savedPrestation.getId());
        version.setVersionNumber(VERSION_NUMBER);
        version.setCampaignTitle(config.campaignTitle());
        version.setCampaignTitleAr(config.campaignTitleAr());
        version.setStatus("PUBLIEE");
        version.setPublishedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        version.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
        PretPrestationVersion savedVersion = versionRepository.saveAndFlush(version);

        configHelper.applyConfigToVersion(savedVersion, config, false);

        if (!type.isPreviouslyUsed()) {
            type.setPreviouslyUsed(true);
            typeRepository.save(type);
        }

        log.info("[PretAffecteSeeder] Prestation '{}' (id={}) et version '{}' (id={}, PUBLIEE) initialisées avec succès.",
                PRESTATION_CODE, savedPrestation.getId(), VERSION_NUMBER, savedVersion.getId());
    }

    /** Ensures value '73' (73 ans — CIR 12/2026 retiree age limit) exists in referentiel for MAX_AGE_AT_MATURITY. */
    private void ensureMaxAge73Referentiel() {
        boolean exists = referentielRepository
                .findByListCodeAndParentCodeAndCodeIgnoreCase(
                        PretReferentielInitializer.LIST_RULE_VALUE,
                        "MAX_AGE_AT_MATURITY",
                        "73"
                )
                .isPresent();
        if (!exists) {
            PretReferentiel item = new PretReferentiel();
            item.setListCode(PretReferentielInitializer.LIST_RULE_VALUE);
            item.setParentCode("MAX_AGE_AT_MATURITY");
            item.setCode("73");
            item.setLabel("73 ans");
            item.setLabelAr("73 سنة");
            item.setDisplayOrder(5);
            item.setActive(true);
            referentielRepository.save(item);
        }
    }

    private ParametricConfigDto buildPretAffecteConfig() {
        // Tab 1 — Avantages
        List<AdvantageItem> advantages = List.of(
                new AdvantageItem(
                        "percent",
                        "Taux d’intérêt 0 %",
                        "نسبة فائدة 0%",
                        "Prêt social sans intérêt accordé par la Fondation (CIR 12/2026).",
                        "سلف اجتماعي بدون فائدة تمنحه المؤسسة طبقا للدورية 12/2026."
                ),
                new AdvantageItem(
                        "wallet",
                        "Montant de 20 000 à 50 000 DH",
                        "مبلغ من 20000 إلى 50000 درهم",
                        "Choix libre par paliers de 5 000 DH selon vos besoins et votre quotité cessible.",
                        "اختيار حر بمضاعفات 5000 درهم حسب الحاجة والحصة القابلة للاقتطاع."
                ),
                new AdvantageItem(
                        "calendar",
                        "Remboursement souple jusqu’à 3 ans",
                        "تسديد مرن يصل إلى 3 سنوات",
                        "Prélèvement bimestriel sur prime (actifs, 1 à 18 échéances) ou mensuel sur pension (retraités, 1 à 36 mois).",
                        "اقتطاع كل شهرين من العلاوة للنشطين (1 إلى 18 قسطا) أو شهري من المعاش للمتقاعدين (1 إلى 36 شهرا)."
                ),
                new AdvantageItem(
                        "shield",
                        "Couverture assurance décès-invalidité",
                        "تغطية التأمين على الوفاة والعجز",
                        "Contrat groupe Sanlam à tarif préférentiel FOS-MEF (police n° 203251).",
                        "عقد تأمين جماعي بتعريفة تفضيلية خاصة بمنخرطي المؤسسة."
                )
        );

        // Tab 2 — Paramètres personnalisés
        List<CustomParamItem> customParameters = List.of(
                new CustomParamItem(
                        null,
                        "PARAM_1",
                        "Motif / Nature du prêt affecté",
                        "سبب طلب السلف المخصص",
                        "SAISIE",
                        "SELECT",
                        null,
                        null,
                        List.of(
                                "Jugement judiciaire imposant le paiement de sommes d’argent",
                                "Changement de situation familiale (mariage, divorce ou décès d’un proche au 1er degré)",
                                "Situation de surendettement",
                                "Inscription des enfants dans l’enseignement supérieur",
                                "Cas de force majeure lié à des difficultés sociales exceptionnelles"
                        ),
                        true,
                        "Sélectionnez le motif officiel correspondant à votre dossier justificatif (CIR 12/2026).",
                        "اختر السبب الرسمي المطابق لوثائق الملف التبريري.",
                        "CUSTOM_FIELDS",
                        true,
                        1,
                        true
                ),
                new CustomParamItem(
                        null,
                        "PARAM_2",
                        "Référence circulaire",
                        "مرجع الدورية",
                        "INFO",
                        "TEXT",
                        "CIR 12/2026 (27/02/2026)",
                        null,
                        List.of(),
                        false,
                        "Référence réglementaire de la campagne Prêt affecté 2026.",
                        "المرجع التنظيمي لحملة السلف المخصص برسم سنة 2026.",
                        null,
                        true,
                        2,
                        true
                ),
                new CustomParamItem(
                        null,
                        "PARAM_3",
                        "Délai de dépôt du dossier physique (Phase 2)",
                        "أجل إيداع الملف الورقي",
                        "INFO",
                        "TEXT",
                        "10 jours après accord préliminaire",
                        "jours",
                        List.of(),
                        false,
                        "Les originaux signés de l’assurance doivent être transmis sous 10 jours après accord préliminaire.",
                        "يجب إيداع أصول وثائق التأمين الموقعة داخل أجل 10 أيام بعد الموافقة المبدئية.",
                        null,
                        true,
                        3,
                        true
                )
        );

        // Tab 3 — Plages de montant & Options de remboursement
        List<RangeItem> amountRanges = List.of(
                new RangeItem(
                        null,
                        "Formule Prêt affecté 2026",
                        "صيغة السلف المخصص 2026",
                        null,
                        null,
                        "20000",
                        "50000",
                        "5000",
                        3,
                        1,
                        36,
                        "PRET",
                        "ALL",
                        "RANGE",
                        null,
                        null,
                        null
                )
        );

        List<RepaymentItem> repaymentOptions = List.of(
                new RepaymentItem(null, "ACTIVE", "PRIME", 1, 18, "BIMONTHLY", null, null, null),
                new RepaymentItem(null, "RETIRED", "PENSION", 1, 36, "MONTHLY", null, null, null)
        );

        // Tab 4 — Frais, Contribution solidaire & Assurance
        List<ChargeItem> charges = List.of(
                new ChargeItem(
                        null,
                        "CHARGE_1",
                        "CONTRIBUTION_SOLIDAIRE",
                        "2.75",
                        null,
                        null,
                        null,
                        "ALL",
                        "Contribution solidaire (2,75 % prélevée une seule fois à l’OV)",
                        "المساهمة التضامنية بنسبة 2.75% تقتطع مرة واحدة عند التحويل",
                        false
                ),
                new ChargeItem(
                        null,
                        "CHARGE_2",
                        "ASSURANCE",
                        "0.50",
                        null,
                        null,
                        null,
                        "ALL",
                        "Assurance Décès-Invalidité Sanlam (barème préférentiel selon montant)",
                        "تأمين الوفاة والعجز حسب سلم مبلغ السلف",
                        true
                ),
                new ChargeItem(
                        null,
                        "CHARGE_3",
                        "FRAIS_CMR",
                        null,
                        "0",
                        null,
                        null,
                        "RETIRED",
                        "Frais de prélèvement CMR (retraités uniquement)",
                        "واجبات الاقتطاع لفائدة الصندوق المغربي للتقاعد",
                        true
                )
        );

        // Tab 5 — Conditions d'éligibilité
        List<RuleItem> eligibilityRules = List.of(
                new RuleItem(
                        null, "REGLE_1", "MEMBER_STATUS_REGULAR",
                        "Situation administrative et financière régulière",
                        "وضعية إدارية ومالية نظامية",
                        "ALL", "EQ", "ACTIVE_OR_RETIRED", "BLOQUANT",
                        "Votre situation administrative et financière doit être régulière (aucun impayé).",
                        "يجب أن تكون وضعيتكم الإدارية والمالية نظامية بدون متأخرات.",
                        1, true
                ),
                new RuleItem(
                        null, "REGLE_2", "SENIORITY_MIN_YEARS",
                        "Ancienneté administrative minimale de 4 ans",
                        "أقدمية إدارية تفوق 4 سنوات",
                        "ALL", "GTE", "4", "BLOQUANT",
                        "Une ancienneté administrative d’au moins 4 ans est requise.",
                        "يشترط التوفر على أقدمية إدارية لا تقل عن 4 سنوات.",
                        2, true
                ),
                new RuleItem(
                        null, "REGLE_3", "VERIFIED_RIB_REQUIRED",
                        "RIB adhérent existant et vérifié",
                        "توفر وتأكيد رقم الحساب البنكي للمنخرط",
                        "ALL", "EXISTS", "true", "BLOQUANT",
                        "Veuillez renseigner et vérifier votre RIB avant de soumettre votre demande.",
                        "يرجى إدخال وتأكيد رقم حسابكم البنكي قبل إرسال الطلب.",
                        3, true
                ),
                new RuleItem(
                        null, "REGLE_4", "CONTACT_COMPLETE",
                        "Coordonnées complètes (e-mail, téléphone et adresse)",
                        "اكتمال بيانات التواصل والعنوان",
                        "ALL", "EXISTS", "true", "BLOQUANT",
                        "Votre adresse e-mail, numéro de téléphone et adresse postale doivent être renseignés.",
                        "يرجى استكمال البريد الإلكتروني ورقم الهاتف والعنوان.",
                        4, true
                ),
                new RuleItem(
                        null, "REGLE_5", "NO_ACTIVE_REQUEST",
                        "Aucune demande en cours pour le prêt affecté",
                        "عدم وجود طلب جار للسلف المخصص",
                        "ALL", "EQ", "true", "BLOQUANT",
                        "Vous avez déjà une demande de prêt affecté en cours de traitement.",
                        "لديكم بالفعل طلب سلف مخصص في طور المعالجة.",
                        5, true
                ),
                new RuleItem(
                        null, "REGLE_6", "QUOTITE_MIN_REMAINING",
                        "Quotité cessible minimale restante après échéance (> 1 500 DH)",
                        "الحصة القابلة للاقتطاع المتبقية بعد القسط تفوق 1500 درهم",
                        "ALL", "GT", "1500", "BLOQUANT",
                        "La quotité cessible restante après déduction de l’échéance doit dépasser 1 500 DH.",
                        "يجب أن يتجاوز المبلغ المتبقي من الحصة القابلة للاقتطاع 1500 درهم.",
                        6, true
                ),
                new RuleItem(
                        null, "REGLE_7", "COOLDOWN_YEARS",
                        "Délai d’inéligibilité de 3 ans après le précédent prêt affecté",
                        "مدة انتظار 3 سنوات بعد أول اقتطاع للسلف المخصص السابق",
                        "ALL", "GTE", "3", "BLOQUANT",
                        "Un délai de 3 ans (36 mois) à compter du premier précompte du prêt affecté précédent est requis.",
                        "يشترط مرور 3 سنوات من تاريخ أول اقتطاع للسلف المخصص السابق.",
                        7, true
                ),
                new RuleItem(
                        null, "REGLE_8", "MAX_CAREER_BENEFITS",
                        "Maximum 3 bénéfices sur le parcours professionnel",
                        "الاستفادة بحد أقصى 3 مرات طوال المسار المهني",
                        "ALL", "LTE", "3", "BLOQUANT",
                        "Vous avez atteint le nombre maximal de 3 bénéfices du prêt affecté sur votre carrière.",
                        "لقد بلغتم الحد الأقصى للاستفادة من السلف المخصص والمحدد في 3 مرات.",
                        8, true
                ),
                new RuleItem(
                        null, "REGLE_9", "MAX_AGE_AT_MATURITY",
                        "Âge limite en fin de remboursement : 73 ans (retraités)",
                        "السن الأقصى عند نهاية السداد 73 سنة للمتقاعدين",
                        "RETIRED", "LTE", "73", "BLOQUANT",
                        "Votre âge en fin de remboursement ne doit pas dépasser 73 ans.",
                        "يجب ألا يتجاوز السن عند نهاية تسديد السلف 73 سنة.",
                        9, true
                )
        );

        // Tab 6 — Pièces justificatives (Phase 1 & Phase 2)
        List<DocumentItem> requiredDocuments = List.of(
                new DocumentItem(
                        null,
                        "PIECE_1",
                        "Dossier justificatif (PDF unique)",
                        "الملف التبريري (ملف واحد بصيغة PDF)",
                        "Scannez en un seul fichier PDF les justificatifs prouvant le motif sélectionné (jugement, acte familial, surendettement, inscription supérieure ou force majeure).",
                        "يرجى مسح جميع الوثائق المثبتة لسبب الطلب في ملف واحد بصيغة PDF.",
                        true,
                        "PHASE_1",
                        "pdf",
                        10485760L,
                        "ALL",
                        1
                ),
                new DocumentItem(
                        null,
                        "PIECE_2",
                        "Original du Bulletin Individuel d’Adhésion (BIA) Assurance signé",
                        "أصل وثيقة الاكتتاب للتأمين على الوفاة موقعة",
                        "À déposer sous 10 jours après l’accord préliminaire (modèle Sanlam — police n° 203251).",
                        "يودع داخل أجل 10 أيام بعد الموافقة المبدئية.",
                        true,
                        "PHASE_2",
                        "pdf",
                        10485760L,
                        "ALL",
                        2
                ),
                new DocumentItem(
                        null,
                        "PIECE_3",
                        "Original des conditions générales et particulières d’assurance signées",
                        "أصل وثيقة الشروط العامة والخاصة للتأمين موقعة",
                        "À déposer sous 10 jours après l’accord préliminaire auprès de la Fondation.",
                        "تودع موقعة داخل أجل 10 أيام بعد الموافقة المبدئية لدى المؤسسة.",
                        true,
                        "PHASE_2",
                        "pdf",
                        10485760L,
                        "ALL",
                        3
                )
        );

        // Tab 7 — Étapes du parcours Adhérent (Front-Office)
        List<WizardStepItem> frontSteps = List.of(
                new WizardStepItem(
                        null, "ETAPE_1", "RIB_VALIDATION",
                        "Validation du RIB adhérent", "تأكيد رقم الحساب البنكي للمنخرط",
                        "Vérifiez votre RIB (24 chiffres) sur lequel sera effectué le virement du prêt.",
                        "تحقق من رقم حسابكم البنكي الذي سيتم تحويل مبلغ السلف إليه.",
                        null, null, true, 1, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_2", "CONTACT_VALIDATION",
                        "Validation e-mail, téléphone et adresse", "تأكيد البريد الإلكتروني والهاتف والعنوان",
                        "Confirmez vos coordonnées personnelles pour le suivi de votre dossier.",
                        "تأكيد معطيات التواصل الخاصة بكم لتتبع ملفكم.",
                        null, null, true, 2, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_3", "AMOUNT_CHOICE",
                        "Choix du montant (20 000 à 50 000 DH)", "اختيار مبلغ السلف",
                        "Choisissez le montant souhaité par paliers de 5 000 DH dans la limite de 50 000 DH.",
                        "اختر المبلغ المطلوب ما بين 20000 و50000 درهم بمضاعفات 5000 درهم.",
                        null, null, true, 3, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_4", "DURATION_CHOICE",
                        "Choix du nombre d’échéances", "اختيار عدد الأقساط",
                        "Sélectionnez la durée de remboursement (1 à 18 primes bimestrielles pour actifs, 1 à 36 mois pour retraités).",
                        "اختر مدة التسديد المناسبة حسب وضعيتكم (نشط أو متقاعد).",
                        null, null, true, 4, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_5", "CUSTOM_FIELDS",
                        "Motif du prêt affecté", "سبب طلب السلف المخصص",
                        "Indiquez la nature du besoin social justifiant votre demande de prêt affecté.",
                        "حدد الحالة الاجتماعية المبررة لطلب السلف المخصص.",
                        null, null, true, 5, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_6", "DOCUMENT_UPLOAD",
                        "Scan & dépôt du dossier justificatif", "إيداع الملف التبريري",
                        "Téléversez votre dossier justificatif complet au format PDF unique.",
                        "قم بتحميل الملف التبريري الكامل في ملف واحد بصيغة PDF.",
                        null, null, true, 6, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_7", "SUMMARY_AMORTIZATION",
                        "Caractéristiques & tableau d’amortissement", "ملخص الطلب وجدول السداد",
                        "Consultez le récapitulatif du prêt, la contribution solidaire (2,75 %) et l’échéancier prévisionnel.",
                        "اطلع على خصائص السلف والمساهمة التضامنية وجدول الأقساط المتوقعة.",
                        null, null, true, 7, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_8", "CONSENT_DEDUCTION",
                        "Autorisation de prélèvement", "الإذن بالاقتطاع",
                        "Validation de l’autorisation irrévocable de prélèvement sur prime ou pension.",
                        "الموافقة على الإذن بالاقتطاع من العلاوة أو المعاش.",
                        "J’autorise la Fondation des Œuvres Sociales du Personnel du Ministère de l’Économie et des Finances à procéder au prélèvement des échéances du présent prêt affecté sur mes primes (actif) ou ma pension CMR (retraité) jusqu’à remboursement intégral.",
                        "أصرح بموافقتي على قيام مؤسسة الأعمال الاجتماعية لموظفي وزارة الاقتصاد والمالية باقتطاع أقساط هذا السلف المخصص من علاواتي أو معاشي إلى غاية التسديد الكامل.",
                        true, 8, "ALL", true
                ),
                new WizardStepItem(
                        null, "ETAPE_9", "CONSENT_INSURANCE",
                        "Autorisation d’assurance décès-invalidité", "الموافقة على التأمين على الوفاة والعجز",
                        "Adhésion à la couverture d’assurance décès-invalidité obligatoire.",
                        "الانخراط في التأمين الإجباري على الوفاة والعجز.",
                        "Je reconnais adhérer au contrat d’assurance groupe décès-invalidité souscrit par la FOS-MEF et m’engage à déposer les originaux signés (BIA et conditions) dans un délai de 10 jours après accord préliminaire.",
                        "أقر بانخراطي في عقد التأمين الجماعي على الوفاة والعجز وألتزم بإيداع الأصول الموقعة داخل أجل 10 أيام بعد الموافقة المبدئية.",
                        true, 9, "ALL", true
                )
        );

        // Tab 8 — Workflow Unifié (14 statuts officiels — Spec Prêt Affecté 2026)
        List<WorkflowStepItem> workflowSteps = List.of(
                new WorkflowStepItem(
                        null, "ENVOYE", "Envoyé", "Envoyé", "مرسل",
                        "Votre demande a bien été transmise à la Fondation.",
                        "تم إرسال طلبكم بنجاح إلى المؤسسة.",
                        1, "CASE_MANAGER", "WAIT", 5, "ALL", "neutral", true, false,
                        List.of(
                                new TransitionItem("SELECTIONNER", "Sélectionner le dossier", "SELECTIONNE", "business:review", false, false),
                                new TransitionItem("REJETER_RESCAN", "Demander un nouveau scan", "REJETE_RESCAN", "business:review", true, true),
                                new TransitionItem("REJETER_METIER", "Rejeter le dossier", "REJETE_METIER", "business:approve", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "REJETE_RESCAN", "Rejeté pour nouveau scan", "Rejeté pour nouveau scan", "مرفوض لإعادة المسح الضوئي",
                        "Une ou plusieurs pièces sont illisibles ou incomplètes. Merci de téléverser un nouveau scan.",
                        "بعض الوثائق غير واضحة أو غير مكتملة. يرجى إعادة تحميل الملف.",
                        2, "ADHERENT", "RESCAN_DOC", 7, "ALL", "warning", false, false,
                        List.of(
                                new TransitionItem("SOUMETTRE_RESCAN", "Soumettre le nouveau scan", "RESCAN", "requests:write", false, false)
                        )
                ),
                new WorkflowStepItem(
                        null, "RESCAN", "Rescan", "Envoyé", "مرسل",
                        "Votre nouveau scan a été transmis au service métier.",
                        "تم إرسال الملف الجديد إلى المصلحة المختصة.",
                        3, "CASE_MANAGER", "WAIT", 5, "ALL", "neutral", false, false,
                        List.of(
                                new TransitionItem("SELECTIONNER", "Sélectionner le dossier", "SELECTIONNE", "business:review", false, false),
                                new TransitionItem("REJETER_RESCAN", "Demander un nouveau scan", "REJETE_RESCAN", "business:review", true, true),
                                new TransitionItem("REJETER_METIER", "Rejeter le dossier", "REJETE_METIER", "business:approve", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "SELECTIONNE", "Sélectionné", "En cours de traitement", "قيد المعالجة",
                        "Votre dossier est retenu et en cours d’instruction par le service métier.",
                        "ملفكم في طور الدراسة من طرف المصلحة المختصة.",
                        4, "CASE_MANAGER", "WAIT", 5, "ALL", "neutral", false, false,
                        List.of(
                                new TransitionItem("VALIDER_METIER", "Valider le dossier (Actifs)", "VALIDE", "business:approve", false, false),
                                new TransitionItem("RESERVER_CMR", "Envoyer pour confirmation CMR (Retraités)", "CONFIRMATION_EN_COURS", "cmr:send", false, false),
                                new TransitionItem("REJETER_METIER", "Rejeter le dossier", "REJETE_METIER", "business:approve", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "CONFIRMATION_EN_COURS", "Confirmation en cours", "En cours de traitement", "قيد المعالجة",
                        "Votre demande est en cours de confirmation auprès de la CMR (retraités).",
                        "طلبكم قيد التأكيد لدى الصندوق المغربي للتقاعد.",
                        5, "CMR", "WAIT", 10, "RETIRED", "neutral", false, false,
                        List.of(
                                new TransitionItem("VALIDER_CMR", "Confirmer la retenue CMR", "CONFIRMATION_VALIDEE", "cmr:confirm", false, false),
                                new TransitionItem("REJETER_CMR", "Rejeter par la CMR", "CONFIRMATION_REJETEE", "cmr:confirm", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "CONFIRMATION_VALIDEE", "Confirmation validée", "En cours de traitement", "قيد المعالجة",
                        "La confirmation CMR a été validée ; votre dossier passe à la validation métier.",
                        "تم تأكيد الاقتطاع من طرف الصندوق المغربي للتقاعد.",
                        6, "CASE_MANAGER", "WAIT", 5, "RETIRED", "neutral", false, false,
                        List.of(
                                new TransitionItem("VALIDER_METIER", "Valider le dossier", "VALIDE", "business:approve", false, false)
                        )
                ),
                new WorkflowStepItem(
                        null, "CONFIRMATION_REJETEE", "Confirmation rejetée", "Rejeté", "مرفوض",
                        "La confirmation de retenue sur pension a été refusée par la CMR.",
                        "تم رفض تأكيد الاقتطاع من طرف الصندوق المغربي للتقاعد.",
                        7, "CMR", "NONE", null, "RETIRED", "danger", false, true,
                        List.of()
                ),
                new WorkflowStepItem(
                        null, "VALIDE", "Validé", "En cours de traitement", "قيد المعالجة",
                        "Votre dossier est validé par le métier et prêt pour transmission à la DAF.",
                        "تمت المصادقة على ملفكم وهو جاهز للإرسال إلى مديرية الشؤون المالية.",
                        8, "BUSINESS_SUPERVISOR", "WAIT", 5, "ALL", "neutral", false, false,
                        List.of(
                                new TransitionItem("ENVOYER_DAF", "Transmettre à la DAF", "ENVOI_DAF", "business:approve", false, false)
                        )
                ),
                new WorkflowStepItem(
                        null, "ENVOI_DAF", "Envoi DAF", "En cours de traitement", "قيد المعالجة",
                        "Votre dossier est transmis à la Direction des Affaires Financières pour visa.",
                        "ملفكم محال على مديرية الشؤون المالية للتأشير.",
                        9, "DAF_VALIDATOR", "WAIT", 5, "ALL", "neutral", false, false,
                        List.of(
                                new TransitionItem("VISER_DAF", "Accorder le visa DAF", "VISE", "finance:approve", false, false),
                                new TransitionItem("RETOUR_DAF", "Retourner au métier", "RETOUR_DAF", "finance:return", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "RETOUR_DAF", "Retour DAF", "En cours de traitement", "قيد المعالجة",
                        "Le dossier a été retourné par la DAF pour complément ou correction.",
                        "تم إرجاع الملف من مديرية الشؤون المالية لاستكمال المعالجة.",
                        10, "CASE_MANAGER", "WAIT", 5, "ALL", "warning", false, false,
                        List.of(
                                new TransitionItem("RENVOYER_DAF", "Renvoyer à la DAF", "ENVOI_DAF", "business:approve", false, true),
                                new TransitionItem("REJETER_METIER", "Rejeter le dossier", "REJETE_METIER", "business:approve", true, true)
                        )
                ),
                new WorkflowStepItem(
                        null, "VISE", "Visé", "En cours de traitement", "قيد المعالجة",
                        "Votre dossier a reçu le visa DAF ; l’ordre de virement est en cours de préparation.",
                        "تم التأشير على ملفكم وجار إعداد أمر التحويل البنكي.",
                        11, "DAF_VALIDATOR", "WAIT", 3, "ALL", "success", false, false,
                        List.of(
                                new TransitionItem("GENERER_OV", "Générer l’ordre de virement", "VIRE", "transfers:write", false, false)
                        )
                ),
                new WorkflowStepItem(
                        null, "VIRE", "Viré", "Viré", "تم التحويل",
                        "Le montant du prêt affecté a été viré sur votre compte bancaire.",
                        "تم تحويل مبلغ السلف المخصص إلى حسابكم البنكي.",
                        12, "DAF_VALIDATOR", "NONE", null, "ALL", "success", false, true,
                        List.of()
                ),
                new WorkflowStepItem(
                        null, "REJETE_METIER", "Rejeté par le métier", "Rejeté", "مرفوض",
                        "Votre demande n’a pas pu être retenue par le service métier.",
                        "تعذر قبول طلبكم من طرف المصلحة المختصة.",
                        13, "CASE_MANAGER", "NONE", null, "ALL", "danger", false, true,
                        List.of()
                ),
                new WorkflowStepItem(
                        null, "DESISTE", "Désisté", "Désisté", "تم التراجع",
                        "Vous vous êtes désisté de votre demande de prêt affecté.",
                        "تم تسجيل تراجعكم عن طلب السلف المخصص.",
                        14, "ADHERENT", "NONE", null, "ALL", "danger", false, true,
                        List.of()
                )
        );

        return new ParametricConfigDto(
                "Prêt affecté 2026",
                "السلف الاجتماعي المخصص برسم سنة 2026",
                LocalDate.of(2026, 3, 17),
                LocalDate.of(2026, 12, 31),
                "Prêt social affecté sans intérêt de 20 000 à 50 000 DH remboursable sur 1 à 3 ans (jusqu’à 18 échéances bimestrielles sur prime pour les actifs et 36 mensualités sur pension pour les retraités). Circulaire CIR 12/2026.",
                "سلف اجتماعي مخصص بدون فائدة يتراوح بين 20000 و50000 درهم قابل للتسديد على مدى سنة إلى ثلاث سنوات عبر اقتطاعات من العلاوة أو المعاش طبقا للدورية 12/2026.",
                "0",
                "4000000",
                true,
                List.of("ENVOYE"),
                advantages,
                amountRanges,
                repaymentOptions,
                charges,
                customParameters,
                eligibilityRules,
                requiredDocuments,
                frontSteps,
                workflowSteps,
                "PRET",
                null,
                null,
                null,
                null,
                null,
                "MANUAL",
                true,
                "BUDGET"
        );
    }
}
