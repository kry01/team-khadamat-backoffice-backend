package ma.gov.finances.fos.backendprestation.pret.service;

import ma.gov.finances.fos.backendprestation.pret.model.PretReferentiel;
import ma.gov.finances.fos.backendprestation.pret.repository.PretReferentielRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PretReferentielInitializer implements ApplicationRunner {

    public static final String LIST_RULE_TYPE = "ELIGIBILITY_RULE_TYPE";
    public static final String LIST_RULE_VALUE = "ELIGIBILITY_RULE_VALUE";
    public static final String LIST_ECHELLE = "ECHELLE";
    public static final String LIST_CHARGE_TYPE = "CHARGE_TYPE";
    public static final String LIST_FRONT_STEP_TYPE = "FRONT_STEP_TYPE";
    public static final String LIST_WORKFLOW_ROLE = "WORKFLOW_ROLE";
    public static final String LIST_REJECTION_REASON = "REJECTION_REASON";
    public static final String LIST_STRUCTURE_METIER = "STRUCTURE_METIER";

    private final PretReferentielRepository repository;

    public PretReferentielInitializer(PretReferentielRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!repository.existsByListCode(LIST_RULE_TYPE)) {
            seedRuleTypesAndValues();
        }
        ensureExtendedPretDonRules();
        if (!repository.existsByListCode(LIST_ECHELLE)) {
            seedEchelles();
        }
        if (!repository.existsByListCode(LIST_CHARGE_TYPE)) {
            seedChargeTypes();
        }
        if (!repository.existsByListCode(LIST_FRONT_STEP_TYPE)) {
            seedFrontStepTypes();
        }
        if (!repository.existsByListCode(LIST_WORKFLOW_ROLE)) {
            seedWorkflowRoles();
        }
        if (!repository.existsByListCode(LIST_REJECTION_REASON)) {
            seedRejectionReasons();
        }
        if (!repository.existsByListCode(LIST_STRUCTURE_METIER)) {
            seedStructuresMetier();
        }
    }

    private void seedStructuresMetier() {
        saveItem(LIST_STRUCTURE_METIER, null, "DPS_PRETS", "Division des Prêts Sociaux", "قسم القروض الاجتماعية", 1);
        saveItem(LIST_STRUCTURE_METIER, null, "DPS_LOGEMENT", "Division Logement & Prêts Affectés", "قسم السكن والقروض المخصصة", 2);
        saveItem(LIST_STRUCTURE_METIER, null, "DPS_AIDES", "Division Aides & Dons Sociaux", "قسم المساعدات والمنح الاجتماعية", 3);
        saveItem(LIST_STRUCTURE_METIER, null, "DPS_ACTION_SOCIALE", "Division Action Sociale", "قسم العمل الاجتماعي", 4);
    }

    private void seedRuleTypesAndValues() {
        addRule(1, "MEMBER_STATUS_REGULAR", "Situation administrative régulière", "وضعية إدارية نظامية", new String[][]{
                {"ACTIVE", "Actif (situation régulière)", "نشط (وضعية نظامية)"},
                {"RETIRED", "Retraité", "متقاعد"},
                {"ACTIVE_OR_RETIRED", "Actif ou Retraité", "نشط أو متقاعد"}
        });
        addRule(2, "SENIORITY_MIN_YEARS", "Ancienneté minimale (années)", "الأقدمية الدنيا (بالسنوات)", new String[][]{
                {"1", "1 an", "سنة واحدة"},
                {"2", "2 ans", "سنتان"},
                {"3", "3 ans", "3 سنوات"},
                {"4", "4 ans", "4 سنوات"},
                {"5", "5 ans", "5 سنوات"},
                {"10", "10 ans", "10 سنوات"}
        });
        addRule(3, "VERIFIED_RIB_REQUIRED", "RIB adhérent renseigné", "توفير رقم الحساب البنكي للمنخرط", new String[][]{
                {"true", "Obligatoire", "إجباري"},
                {"false", "Optionnel", "اختياري"}
        });
        addRule(4, "NOTARY_RIB_REQUIRED", "Coordonnées & RIB du notaire obligatoires", "بيانات ورقم الحساب البنكي للموثق", new String[][]{
                {"true", "Obligatoire", "إجباري"},
                {"false", "Optionnel", "اختياري"}
        });
        addRule(5, "CONTACT_COMPLETE", "E-mail, téléphone et adresse renseignés", "اكتمال بيانات التواصل والعنوان", new String[][]{
                {"true", "Obligatoire", "إجباري"},
                {"false", "Optionnel", "اختياري"}
        });
        addRule(6, "NO_ACTIVE_REQUEST", "Aucune demande en cours pour cette prestation", "عدم وجود طلب جار لنفس الخدمة", new String[][]{
                {"true", "Oui (une seule demande à la fois)", "نعم (طلب واحد في نفس الوقت)"},
                {"false", "Non (plusieurs demandes autorisées)", "لا (السماح بعدة طلبات)"}
        });
        addRule(7, "QUOTITE_MIN_REMAINING", "Quotité cessible / reliquat minimal restant (DH)", "الحد الأدنى المتبقي من الحصة القابلة للاقتطاع (درهم)", new String[][]{
                {"1000", "1 000 DH", "1000 درهم"},
                {"1500", "1 500 DH", "1500 درهم"},
                {"2000", "2 000 DH", "2000 درهم"},
                {"2500", "2 500 DH", "2500 درهم"},
                {"3000", "3 000 DH", "3000 درهم"},
                {"4000", "4 000 DH", "4000 درهم"}
        });
        addRule(8, "MAX_CAREER_BENEFITS", "Nombre maximal de bénéfices sur la carrière", "العدد الأقصى للاستفادة طوال المسار المهني", new String[][]{
                {"1", "1 fois", "مرة واحدة"},
                {"2", "2 fois", "مرتان"},
                {"3", "3 fois", "3 مرات"},
                {"5", "5 fois", "5 مرات"}
        });
        addRule(9, "COOLDOWN_YEARS", "Délai d’attente depuis la prestation précédente (années)", "مدة الانتظار بعد آخر استفادة (بالسنوات)", new String[][]{
                {"1", "1 an", "سنة واحدة"},
                {"2", "2 ans", "سنتان"},
                {"3", "3 ans", "3 سنوات"},
                {"5", "5 ans", "5 سنوات"}
        });
        addRule(10, "MAX_AGE_AT_MATURITY", "Âge limite en fin de remboursement (ans)", "السن الأقصى عند نهاية السداد (بالسنوات)", new String[][]{
                {"60", "60 ans", "60 سنة"},
                {"63", "63 ans", "63 سنة"},
                {"65", "65 ans", "65 سنة"},
                {"70", "70 ans", "70 سنة"},
                {"75", "75 ans", "75 سنة"}
        });
        addRule(11, "NON_CUMUL_PRESTATIONS", "Non-cumul avec d’autres prestations", "عدم الجمع مع خدمات أخرى", new String[][]{
                {"TOUTES", "Aucune autre prestation active", "عدم الجمع مع أي خدمة أخرى"},
                {"LOGEMENT", "Prêts logement uniquement", "القروض السكنية فقط"},
                {"SOCIAL", "Prêts sociaux uniquement", "القروض الاجتماعية فقط"}
        });
    }

    private void addRule(int order, String code, String labelFr, String labelAr, String[][] values) {
        saveItem(LIST_RULE_TYPE, null, code, labelFr, labelAr, order);
        int vOrder = 1;
        for (String[] val : values) {
            saveItem(LIST_RULE_VALUE, code, val[0], val[1], val[2], vOrder++);
        }
    }

    /** Idempotently adds extended Prêt / Don eligibility rules (Genre, Situation familiale, Province, Famille, Fréquence). */
    private void ensureExtendedPretDonRules() {
        ensureRule(12, "GENDER_REQUIRED", "Genre de l’adhérent requis", "جنس المنخرط المطلوب", new String[][]{
                {"F", "Féminin (Adhérente)", "أنثى"},
                {"M", "Masculin (Adhérent)", "ذكر"}
        });
        ensureRule(13, "MARITAL_STATUS_REQUIRED", "Situation familiale requise", "الحالة العائلية المطلوبة", new String[][]{
                {"M", "Marié(e)", "متزوج(ة)"},
                {"C", "Célibataire", "أعزب / عزباء"},
                {"D", "Divorcé(e)", "مطلق(ة)"},
                {"V", "Veuf / Veuve", "أرمل(ة)"}
        });
        ensureRule(14, "ELIGIBLE_PROVINCE", "Province d’affectation éligible", "إقليم التعيين المؤهل", new String[][]{
                {"PROVINCES_TRANSPORT_AERIEN", "25 provinces éligibles (Transport aérien)", "الأقاليم الـ 25 المؤهلة للنقل الجوي"}
        });
        ensureRule(15, "FAMILY_DATA_REQUIRED", "Données famille à jour (Conjoint / Enfants)", "تحديث معطيات الأسرة (الزوج والأبناء)", new String[][]{
                {"ENFANTS_SCOLARISES", "Enfant scolarisé (Primaire / Collège / Lycée)", "طفل متمدرس (ابتدائي / إعدادي / ثانوي)"},
                {"CONJOINT_ET_ENFANTS", "Conjoint et enfants enregistrés", "تسجيل الزوج والأبناء"}
        });
        ensureRule(16, "BENEFIT_FREQUENCY", "Fréquence / Unité de plafond de bénéfice", "وتيرة الاستفادة المسموح بها", new String[][]{
                {"PAR_CARRIERE", "Une seule fois par parcours professionnel", "مرة واحدة طوال المسار المهني"},
                {"PAR_AN", "1 fois par an", "مرة واحدة في السنة"},
                {"PAR_2_ANS", "1 fois tous les 2 ans", "مرة واحدة كل سنتين"},
                {"PAR_ENFANT", "1 fois par enfant", "مرة واحدة لكل طفل"},
                {"PAR_GROSSESSE", "1 fois par grossesse", "مرة واحدة لكل حمل"},
                {"4_VOYAGES_PAR_AN", "4 voyages (aller-retour) par an", "4 رحلات ذهابا وإيابا في السنة"}
        });
        ensureRule(17, "FINANCIAL_SITUATION_REGULAR", "Situation financière régulière (Impayés = 0)", "الوضعية المالية النظامية (بدون متأخرات)", new String[][]{
                {"ALL", "Tous les impayés (= 0)", "جميع المتأخرات (= 0)"},
                {"impayes_cotisation", "Impayés cotisation (= 0)", "متأخرات الانخراط (= 0)"},
                {"impayes_prets_sur_prime", "Impayés prêts sur prime (= 0)", "متأخرات القروض على المنحة (= 0)"},
                {"impayes_pret_sur_salaire", "Impayés prêt sur salaire (= 0)", "متأخرات القرض على الأجر (= 0)"},
                {"releve", "Relevé (= 0)", "الكشف (= 0)"},
                {"reste_karia", "Reste Karia (= 0)", "باقي كارية (= 0)"}
        });
        ensureRule(18, "CUSTOM_ADHERENT_FIELD", "Condition personnalisée sur un champ Adhérent", "شرط مخصص على معطى من معطيات المنخرط", new String[][]{});
    }

    private void ensureRule(int order, String code, String labelFr, String labelAr, String[][] values) {
        if (repository.findByListCodeAndCodeIgnoreCase(LIST_RULE_TYPE, code).isEmpty()) {
            saveItem(LIST_RULE_TYPE, null, code, labelFr, labelAr, order);
        }
        int vOrder = 1;
        for (String[] val : values) {
            if (repository.findByListCodeAndParentCodeAndCodeIgnoreCase(LIST_RULE_VALUE, code, val[0]).isEmpty()) {
                saveItem(LIST_RULE_VALUE, code, val[0], val[1], val[2], vOrder);
            }
            vOrder++;
        }
    }

    private void seedEchelles() {
        for (int i = 1; i <= 11; i++) {
            saveItem(LIST_ECHELLE, null, String.valueOf(i), "Échelle " + i, "السلم " + i, i);
        }
        saveItem(LIST_ECHELLE, null, "12", "Hors échelle (HE)", "خارج السلم", 12);
    }

    private void seedChargeTypes() {
        saveItem(LIST_CHARGE_TYPE, null, "CONTRIBUTION_SOLIDAIRE", "Contribution solidaire", "المساهمة التضامنية", 1);
        saveItem(LIST_CHARGE_TYPE, null, "FRAIS_DOSSIER", "Frais de dossier", "مصاريف الملف", 2);
        saveItem(LIST_CHARGE_TYPE, null, "ASSURANCE", "Assurance Décès-Invalidité", "تأمين الوفاة والعجز", 3);
        saveItem(LIST_CHARGE_TYPE, null, "FRAIS_CMR", "Frais CMR", "مصاريف الصندوق المغربي للتقاعد", 4);
    }

    private void seedFrontStepTypes() {
        saveItem(LIST_FRONT_STEP_TYPE, null, "RIB_VALIDATION", "Validation / Saisie du RIB adhérent", "تأكيد رقم الحساب البنكي للمنخرط", 1);
        saveItem(LIST_FRONT_STEP_TYPE, null, "CONTACT_VALIDATION", "Validation coordonnées personnelles & échelle", "تأكيد البيانات الشخصية والسلم", 2);
        saveItem(LIST_FRONT_STEP_TYPE, null, "NOTARY_VALIDATION", "Saisie coordonnées & RIB du notaire", "إدخال بيانات ورقم حساب الموثق", 3);
        saveItem(LIST_FRONT_STEP_TYPE, null, "AMOUNT_CHOICE", "Choix du montant (selon paliers / échelle)", "اختيار المبلغ المطلوب", 4);
        saveItem(LIST_FRONT_STEP_TYPE, null, "DURATION_CHOICE", "Choix de la durée / nombre d’échéances", "اختيار المدة وعدد الأقساط", 5);
        saveItem(LIST_FRONT_STEP_TYPE, null, "AMOUNT_DURATION", "Choix groupé Montant + Durée", "اختيار المبلغ والمدة", 6);
        saveItem(LIST_FRONT_STEP_TYPE, null, "CUSTOM_FIELDS", "Saisie des paramètres personnalisés", "تعبئة الحقول المخصصة", 7);
        saveItem(LIST_FRONT_STEP_TYPE, null, "DOCUMENT_UPLOAD", "Scan & dépôt des justificatifs", "إيداع الوثائق التبريرية", 8);
        saveItem(LIST_FRONT_STEP_TYPE, null, "SUMMARY_AMORTIZATION", "Récapitulatif & tableau d’amortissement", "ملخص الطلب وجدول السداد", 9);
        saveItem(LIST_FRONT_STEP_TYPE, null, "CONSENT_DEDUCTION", "Autorisation de prélèvement", "الإذن بالاقتطاع", 10);
        saveItem(LIST_FRONT_STEP_TYPE, null, "CONSENT_INSURANCE", "Autorisation d’assurance & conditions", "الموافقة على التأمين والشروط", 11);
    }

    private void seedWorkflowRoles() {
        saveItem(LIST_WORKFLOW_ROLE, null, "ADHERENT", "Adhérent (Front-Office)", "المنخرط", 1);
        saveItem(LIST_WORKFLOW_ROLE, null, "CASE_MANAGER", "Gestionnaire métier", "مسير الملفات", 2);
        saveItem(LIST_WORKFLOW_ROLE, null, "BUSINESS_SUPERVISOR", "Responsable métier", "المسؤول الوظيفي", 3);
        saveItem(LIST_WORKFLOW_ROLE, null, "CMR", "Partenaire CMR (Retraités)", "الصندوق المغربي للتقاعد", 4);
        saveItem(LIST_WORKFLOW_ROLE, null, "DAF_VALIDATOR", "Validateur financier DAF", "مديرية الشؤون المالية", 5);
    }

    private void seedRejectionReasons() {
        saveItem(LIST_REJECTION_REASON, null, "DOC_INCOMPLET", "Pièce justificative illisible ou incomplète", "وثيقة غير واضحة أو غير مكتملة", 1);
        saveItem(LIST_REJECTION_REASON, null, "QUOTITE_INSUFFISANTE", "Quotité cessible insuffisante", "الحصة القابلة للاقتطاع غير كافية", 2);
        saveItem(LIST_REJECTION_REASON, null, "ANCIENNETE_INSUFFISANTE", "Ancienneté administrative insuffisante", "الأقدمية الإدارية غير كافية", 3);
        saveItem(LIST_REJECTION_REASON, null, "RIB_NON_CONFORME", "RIB adhérent ou notaire non conforme", "رقم الحساب البنكي غير مطابق", 4);
        saveItem(LIST_REJECTION_REASON, null, "HORS_DELAI", "Demande déposée hors délai de campagne", "طلب مقدم خارج آجال الحملة", 5);
    }

    private void saveItem(String listCode, String parentCode, String code, String label, String labelAr, int order) {
        PretReferentiel r = new PretReferentiel();
        r.setListCode(listCode);
        r.setParentCode(parentCode);
        r.setCode(code);
        r.setLabel(label);
        r.setLabelAr(labelAr);
        r.setDisplayOrder(order);
        r.setActive(true);
        repository.save(r);
    }
}
