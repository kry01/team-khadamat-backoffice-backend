package ma.gov.finances.fos.backendprestation.pret.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.gov.finances.fos.backendprestation.pret.dto.PretBackofficeDtos.ParametricConfigDto;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import ma.gov.finances.fos.backendprestation.pret.model.PretPrestationVersion;
import ma.gov.finances.fos.backendprestation.pret.model.PretTypePrestation;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretPrestationVersionRepository;
import ma.gov.finances.fos.backendprestation.pret.repository.PretTypePrestationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Idempotent database seeder for all created Pret types, prestations, versions,
 * and their complete 8-section parametrage data.
 * Loads data from {@code classpath:seed/pret_prestations_seed.json}.
 *
 * Runs at {@code @Order(35)}, right after {@link PretAffecteSeeder} ({@code @Order(30)}).
 * Strictly non-destructive: skips any type or prestation whose code already exists.
 */
@Component
@Order(35)
public class PretCatalogSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PretCatalogSeeder.class);
    private static final String SEED_PATH = "seed/pret_prestations_seed.json";

    private final PretTypePrestationRepository typeRepository;
    private final PretPrestationRepository prestationRepository;
    private final PretPrestationVersionRepository versionRepository;
    private final PretParametricConfigHelper configHelper;
    private final ObjectMapper objectMapper;

    public PretCatalogSeeder(
            PretTypePrestationRepository typeRepository,
            PretPrestationRepository prestationRepository,
            PretPrestationVersionRepository versionRepository,
            PretParametricConfigHelper configHelper,
            ObjectMapper objectMapper
    ) {
        this.typeRepository = typeRepository;
        this.prestationRepository = prestationRepository;
        this.versionRepository = versionRepository;
        this.configHelper = configHelper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ClassPathResource resource = new ClassPathResource(SEED_PATH);
        if (!resource.exists()) {
            log.warn("[PretCatalogSeeder] Fichier '{}' introuvable — seed ignoré.", SEED_PATH);
            return;
        }

        CatalogSeedBundle bundle;
        try (InputStream is = resource.getInputStream()) {
            bundle = objectMapper.readValue(is, CatalogSeedBundle.class);
        } catch (Exception e) {
            log.error("[PretCatalogSeeder] Impossible de lire '{}' : {}", SEED_PATH, e.getMessage(), e);
            return;
        }

        int createdTypes = seedTypes(bundle.types());
        int createdPrestations = seedPrestations(bundle.prestations());

        if (createdTypes > 0 || createdPrestations > 0) {
            log.info("[PretCatalogSeeder] Seed terminé : {} type(s) et {} prestation(s) créée(s) avec leurs paramétrages.",
                    createdTypes, createdPrestations);
        } else {
            log.debug("[PretCatalogSeeder] Tous les types et prestations du seed sont déjà présents.");
        }
    }

    private int seedTypes(List<TypeSeed> items) {
        if (items == null || items.isEmpty()) return 0;
        int created = 0;
        for (TypeSeed t : items) {
            if (t.code() == null || t.code().isBlank() || typeRepository.findByCodeIgnoreCase(t.code()).isPresent()) {
                continue;
            }
            PretTypePrestation entity = new PretTypePrestation();
            entity.setCode(t.code().trim().toUpperCase());
            entity.setLabel(t.label());
            entity.setLabelAr(t.labelAr());
            entity.setDescription(t.description());
            entity.setIcon(t.icon() != null && !t.icon().isBlank() ? t.icon() : "wallet");
            entity.setTemplateConfigJson(t.templateConfigJson());
            typeRepository.saveAndFlush(entity);
            created++;
        }
        return created;
    }

    private int seedPrestations(List<PrestationSeed> items) {
        if (items == null || items.isEmpty()) return 0;
        int created = 0;
        for (PrestationSeed p : items) {
            if (p.code() == null || p.code().isBlank() || prestationRepository.existsByCodeIgnoreCase(p.code())) {
                continue;
            }

            PretPrestation entity = new PretPrestation();
            entity.setCode(p.code().trim().toUpperCase());
            entity.setTemplateLabel(p.templateLabel() != null ? p.templateLabel() : "Personnalisé");
            entity.setLabel(p.label());
            entity.setLabelAr(p.labelAr());
            entity.setTagline(p.tagline());
            entity.setTaglineAr(p.taglineAr());
            entity.setDescription(p.description());
            entity.setDescriptionAr(p.descriptionAr());
            entity.setIcon(p.icon() != null && !p.icon().isBlank() ? p.icon() : "wallet");
            entity.setColor(p.color() != null && !p.color().isBlank() ? p.color() : "pink");
            entity.setBadge(p.badge());
            entity.setBadgeAr(p.badgeAr());
            entity.setDisplayOrder(p.displayOrder() != null ? p.displayOrder() : 1);
            entity.setActive(p.active());
            entity.setCreatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
            PretPrestation savedPrestation = prestationRepository.saveAndFlush(entity);

            if (p.versions() != null) {
                for (VersionSeed v : p.versions()) {
                    PretPrestationVersion pv = new PretPrestationVersion();
                    pv.setPrestationId(savedPrestation.getId());
                    pv.setVersionNumber(v.versionNumber());
                    pv.setCampaignTitle(v.campaignTitle());
                    pv.setCampaignTitleAr(v.campaignTitleAr());
                    String status = v.status() != null && !v.status().isBlank() ? v.status().trim().toUpperCase() : "BROUILLON";
                    pv.setStatus(status);
                    pv.setAnnualRate(BigDecimal.ZERO);
                    pv.setAllowWithdrawal(true);
                    pv.setWithdrawalStatuses("ENVOYE");
                    if ("PUBLIEE".equals(status)) {
                        pv.setPublishedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
                    }
                    pv.setUpdatedAtUtc(LocalDateTime.now(ZoneOffset.UTC));
                    PretPrestationVersion savedVersion = versionRepository.saveAndFlush(pv);

                    if (v.config() != null) {
                        configHelper.applyConfigToVersion(savedVersion, v.config(), false);
                    }
                }
            }
            created++;
        }
        return created;
    }

    public record CatalogSeedBundle(
            List<TypeSeed> types,
            List<PrestationSeed> prestations
    ) {}

    public record TypeSeed(
            String code,
            String label,
            String labelAr,
            String description,
            String icon,
            String templateConfigJson
    ) {}

    public record PrestationSeed(
            String code,
            String templateLabel,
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
            List<VersionSeed> versions
    ) {}

    public record VersionSeed(
            String versionNumber,
            String campaignTitle,
            String campaignTitleAr,
            String status,
            ParametricConfigDto config
    ) {}
}
