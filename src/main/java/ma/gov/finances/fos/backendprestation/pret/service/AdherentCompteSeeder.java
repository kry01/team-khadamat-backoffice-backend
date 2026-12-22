package ma.gov.finances.fos.backendprestation.pret.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.model.Profil;
import ma.gov.finances.fos.backendprestation.model.SituationAdherent;
import ma.gov.finances.fos.backendprestation.repository.AdherentRepository;
import ma.gov.finances.fos.backendprestation.repository.GestionnaireRepository;
import ma.gov.finances.fos.backendprestation.repository.SituationAdherentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Idempotent database seeder for test/dev Adherents, SituationAdherent, and Compte records.
 * Loads data from {@code classpath:seed/adherents_comptes_seed.json}.
 *
 * Strictly non-destructive: skips any record whose matricule/email already exists.
 * For {@code dbo.Compte} (owned by fos-siteweb-backend), inserts only if the table already exists.
 */
@Component
@Order(25)
public class AdherentCompteSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdherentCompteSeeder.class);
    private static final String SEED_PATH = "seed/adherents_comptes_seed.json";

    private final AdherentRepository adherentRepository;
    private final SituationAdherentRepository situationRepository;
    private final GestionnaireRepository gestionnaireRepository;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public AdherentCompteSeeder(
            AdherentRepository adherentRepository,
            SituationAdherentRepository situationRepository,
            GestionnaireRepository gestionnaireRepository,
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper
    ) {
        this.adherentRepository = adherentRepository;
        this.situationRepository = situationRepository;
        this.gestionnaireRepository = gestionnaireRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ClassPathResource resource = new ClassPathResource(SEED_PATH);
        if (!resource.exists()) {
            log.warn("[AdherentCompteSeeder] Fichier '{}' introuvable — seed ignoré.", SEED_PATH);
            return;
        }

        SeedBundle bundle;
        try (InputStream is = resource.getInputStream()) {
            bundle = objectMapper.readValue(is, SeedBundle.class);
        } catch (Exception e) {
            log.error("[AdherentCompteSeeder] Impossible de lire '{}' : {}", SEED_PATH, e.getMessage(), e);
            return;
        }

        int createdAdherents = seedAdherents(bundle.adherents());
        int createdSituations = seedSituations(bundle.situations());
        int createdGestionnaires = seedGestionnaires(bundle.gestionnaires());
        int createdComptes = seedComptesIfTableExists(bundle.comptes());

        if (createdAdherents > 0 || createdSituations > 0 || createdGestionnaires > 0 || createdComptes > 0) {
            log.info("[AdherentCompteSeeder] Seed terminé : {} adhérent(s), {} situation(s), {} gestionnaire(s), {} compte(s) créé(s).",
                    createdAdherents, createdSituations, createdGestionnaires, createdComptes);
        } else {
            log.debug("[AdherentCompteSeeder] Toutes les données de seed sont déjà présentes.");
        }
    }

    private int seedAdherents(List<AdherentSeed> items) {
        if (items == null || items.isEmpty()) return 0;
        int created = 0;
        for (AdherentSeed s : items) {
            if (s.matricule() == null || adherentRepository.findAdherentByMatricule(s.matricule()) != null) {
                continue;
            }
            Adherent a = new Adherent();
            a.setMatricule(s.matricule());
            a.setNom_prenom_adherent(s.nomPrenomAdherent());
            a.setNom_adherent(s.nomAdherent());
            a.setPrenom_adherent(s.prenomAdherent());
            a.setNom_ar(s.nomAr());
            a.setPrenom_ar(s.prenomAr());
            a.setCin(s.cin());
            a.setGsm(s.gsm());
            a.setEmail(s.email());
            a.setRib(s.rib());
            a.setStatut_rib(s.statutRib());
            a.setAdresse(s.adresse());
            a.setDirection(s.direction());
            a.setService(s.service());
            a.setSituation_famille(s.situationFamille());
            a.setGenre(s.genre());
            a.setEchelle(s.echelle());
            a.setEchelon(s.echelon());
            a.setDate_naissance(parseDate(s.dateNaissance()));
            a.setDate_adhesion(parseDate(s.dateAdhesion()));
            a.setDate_recrutement(parseDate(s.dateRecrutement()));
            a.setDate_retraite(parseDate(s.dateRetraite()));
            a.setCategorie_position(s.categoriePosition());
            a.setPension(s.pension());
            a.setADroitAaccesAprestation(s.aDroitAaccesAprestation());
            adherentRepository.save(a);
            created++;
        }
        return created;
    }

    private int seedSituations(List<SituationSeed> items) {
        if (items == null || items.isEmpty()) return 0;
        int created = 0;
        for (SituationSeed s : items) {
            if (s.matricule() == null || situationRepository.findSituationAdherentByMatricule(s.matricule()) != null) {
                continue;
            }
            SituationAdherent entity = new SituationAdherent();
            entity.setMatricule(s.matricule());
            entity.setNbrEnfants(s.nbrEnfants());
            entity.setImpayesCotisation(s.impayesCotisation());
            entity.setImpayesPretsSurPrime(s.impayesPretsSurPrime());
            entity.setImpayesPretSurSalaire(s.impayesPretSurSalaire());
            entity.setReleve(s.releve());
            entity.setResteKaria(s.resteKaria());
            entity.setBeneficiairePrestationLogement(s.beneficiairePrestationLogement());
            entity.setBeneficiairePretLogement(s.beneficiairePretLogement());
            entity.setBeneficiaireProjetLogement(s.beneficiaireProjetLogement());
            entity.setBeneficiaireRistourne(s.beneficiaireRistourne());
            entity.setQuotiteCessible(s.quotiteCessible());
            situationRepository.save(entity);
            created++;
        }
        return created;
    }

    private int seedGestionnaires(List<GestionnaireSeed> items) {
        if (items == null || items.isEmpty()) return 0;
        int created = 0;
        for (GestionnaireSeed g : items) {
            if (g.username() == null || g.username().isBlank()) continue;
            if (gestionnaireRepository.findByUsername(g.username()).isPresent()) {
                continue;
            }
            Gestionnaire entity = new Gestionnaire();
            entity.setMatricule(g.matricule());
            entity.setNom(g.nom());
            entity.setPrenom(g.prenom());
            entity.setUsername(g.username());
            entity.setEmail(g.email());
            entity.setPassword(g.password());
            entity.setProfil(Profil.valueOf(g.profil().trim().toUpperCase()));
            entity.setActif(g.actif() != null ? g.actif() : true);
            entity.setTentativesEchec(0);
            gestionnaireRepository.save(entity);
            created++;
        }
        return created;
    }

    private int seedComptesIfTableExists(List<CompteSeed> items) {
        if (items == null || items.isEmpty()) return 0;

        Integer tableExists = jdbcTemplate.queryForObject(
                "SELECT CASE WHEN OBJECT_ID(N'dbo.Compte', N'U') IS NOT NULL THEN 1 ELSE 0 END",
                Integer.class
        );
        if (tableExists == null || tableExists == 0) {
            log.info("[AdherentCompteSeeder] Table dbo.Compte absente — démarrez fos-siteweb-backend pour la créer puis redémarrez.");
            return 0;
        }

        int created = 0;
        Timestamp now = Timestamp.from(Instant.now());
        for (CompteSeed c : items) {
            if (c.email() == null || c.email().isBlank()) continue;
            Integer existing = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM dbo.Compte WHERE LOWER(email) = LOWER(?) OR (matricule IS NOT NULL AND matricule = ?)",
                    Integer.class,
                    c.email(),
                    c.matricule()
            );
            if (existing != null && existing > 0) {
                continue;
            }

            jdbcTemplate.update(
                    """
                    INSERT INTO dbo.Compte (
                        matricule, email, nom_fr, prenom_fr, nom_ar, prenom_ar,
                        tel, genre, direction, echelle, region, ville, type_adherent,
                        date_naissance, date_recrutement, password,
                        droit_connexion, isActive, isAdmin, otp_verified,
                        failedLoginAttempts, failedOtpAttempts, tokenVersion,
                        createdAt, updatedAt
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    c.matricule(),
                    c.email(),
                    c.nomFr(),
                    c.prenomFr(),
                    c.nomAr(),
                    c.prenomAr(),
                    c.tel(),
                    c.genre(),
                    c.direction(),
                    c.echelle(),
                    c.region(),
                    c.ville(),
                    c.typeAdherent(),
                    toSqlDate(parseDate(c.dateNaissance())),
                    toSqlDate(parseDate(c.dateRecrutement())),
                    c.password(),
                    c.droitConnexion() != null ? c.droitConnexion() : true,
                    c.isActive() != null ? c.isActive() : true,
                    c.isAdmin() != null ? c.isAdmin() : false,
                    false,
                    0,
                    0,
                    0,
                    now,
                    now
            );
            created++;
        }
        return created;
    }

    private static LocalDate parseDate(String iso) {
        if (iso == null || iso.isBlank()) return null;
        return LocalDate.parse(iso.trim());
    }

    private static Date toSqlDate(LocalDate d) {
        return d == null ? null : Date.valueOf(d);
    }

    public record SeedBundle(
            List<AdherentSeed> adherents,
            List<SituationSeed> situations,
            List<CompteSeed> comptes,
            List<GestionnaireSeed> gestionnaires
    ) {}

    public record GestionnaireSeed(
            String matricule,
            String nom,
            String prenom,
            String username,
            String email,
            String password,
            String profil,
            Boolean actif
    ) {}

    public record AdherentSeed(
            Integer matricule,
            String nomPrenomAdherent,
            String nomAdherent,
            String prenomAdherent,
            String nomAr,
            String prenomAr,
            String cin,
            String gsm,
            String email,
            String rib,
            String statutRib,
            String adresse,
            String direction,
            String service,
            String situationFamille,
            String genre,
            String echelle,
            String echelon,
            String dateNaissance,
            String dateAdhesion,
            String dateRecrutement,
            String dateRetraite,
            String categoriePosition,
            String pension,
            Boolean aDroitAaccesAprestation
    ) {}

    public record SituationSeed(
            Integer matricule,
            Integer nbrEnfants,
            double impayesCotisation,
            double impayesPretsSurPrime,
            double impayesPretSurSalaire,
            double releve,
            double resteKaria,
            Boolean beneficiairePrestationLogement,
            Boolean beneficiairePretLogement,
            Boolean beneficiaireProjetLogement,
            Boolean beneficiaireRistourne,
            Double quotiteCessible
    ) {}

    public record CompteSeed(
            String matricule,
            String email,
            String nomFr,
            String prenomFr,
            String nomAr,
            String prenomAr,
            String tel,
            String genre,
            String direction,
            String echelle,
            String region,
            String ville,
            String typeAdherent,
            String dateNaissance,
            String dateRecrutement,
            String password,
            Boolean droitConnexion,
            Boolean isActive,
            Boolean isAdmin
    ) {}
}
