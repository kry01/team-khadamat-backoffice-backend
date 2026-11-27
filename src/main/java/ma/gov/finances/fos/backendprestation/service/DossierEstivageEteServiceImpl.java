package ma.gov.finances.fos.backendprestation.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.*;
import ma.gov.finances.fos.backendprestation.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j

public class DossierEstivageEteServiceImpl implements DossierEstivageEteService {
    private final DossierEstivageEteRepository dossierEstivageEteRepository;
    private final EstivagePrestationRepository estivagePrestationRepository;
    private final AdherentRepository adherentRepository;
    private final AdherentServiceImpl adherentService;
    private final ScoreCalculatorService scoreCalculatorService;
    private final SituationAdherentRepository situationAdherentRepository;
    private final HistoriqueDossierEstivageEteRepository historiqueDossierEstivageRepository;
    private final BeneficeEstivageRepository beneficeEstivageRepository;
    private final EmailService emailService; // Injection du service d'email

    @Value("${fichier.upload.directory}")
    private String uploadDir;

    @Override
    public List<DossierEstivageEte> getAllDossierEstivageEtes() {
        return dossierEstivageEteRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DossierEstivageEte> getAllDossierEstivageEtes(Integer annee) {
        return dossierEstivageEteRepository.findAllForList(annee);
    }

    @Override
    public DossierEstivageEte getDossierEstivageEteById(Long id) throws ElementNotFoundException {
        return dossierEstivageEteRepository.findById(id)
                .orElseThrow(() -> new ElementNotFoundException("Aucun dossierEstivageEte trouvé pour ID " + id));
    }

    @Override
    public DossierEstivageEte updateDossierEstivageEte(Long id, DossierEstivageEte dossierEstivageEte) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte1 = dossierEstivageEteRepository.findById(id).orElseThrow(() -> new ElementNotFoundException("Aucun dossierEstivageEte trouvé"));
        dossierEstivageEte.setId(dossierEstivageEte1.getId());

        if (!(dossierEstivageEte1.getDernierStatut().equals(dossierEstivageEte.getDernierStatut()))) {
            HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
            historique.setDossier(dossierEstivageEte);
            historique.setNumeroDossier(dossierEstivageEte.getNumeroDossier());
            historique.setDateModif(new Date());
            historique.setStatut(dossierEstivageEte.getDernierStatut());
            historiqueDossierEstivageRepository.save(historique);
        }
        return dossierEstivageEteRepository.save(dossierEstivageEte);
    }

    private boolean estRetraite(Integer matricule) {
        Adherent adherent = adherentRepository.findAdherentByMatricule(matricule);
        return (adherent.getPosition().getType().equalsIgnoreCase("ret") ||
                adherent.getPosition().getType().equalsIgnoreCase("dcd"))
                && adherent.getPosition().isDroit();
    }

    private boolean estDCD(Integer matricule) {
        Adherent adherent = adherentRepository.findAdherentByMatricule(matricule);
        return (adherent.getPosition().getType().equalsIgnoreCase("dcd")
                && adherent.getPosition().isDroit());
    }


//    private VerificationResult verifierEligibiliteRetraite(Integer matricule, int anneeEnCours) {
//        VerificationResult result = new VerificationResult();
//
//        if (!estRetraite(matricule)) {
//            result.setEligible(true);
//            result.setMessage("Non retraité, pas de restriction");
//            return result;
//        }
//
//        List<BeneficeEstivage> benefices = beneficeEstivageRepository.findBeneficeEstivagesByMatricule(matricule);
//
//        if (benefices.isEmpty()) {
//            result.setEligible(true);
//            result.setMessage("Jamais bénéficié, éligible");
//            return result;
//        }
//
//        Integer derniereAnneeBenefice = benefices.stream()
//                .map(BeneficeEstivage::getAnnee)
//                .max(Integer::compareTo)
//                .orElse(null);
//
//        if (derniereAnneeBenefice == null) {
//            result.setEligible(true);
//            result.setMessage("Information manquante, éligible par défaut");
//            return result;
//        }
//
//        boolean eligible = derniereAnneeBenefice < anneeEnCours - 3;
//
//        if (eligible) {
//            result.setEligible(true);
//            result.setMessage("Dernier bénéfice en " + derniereAnneeBenefice + ", éligible");
//        } else {
//            result.setEligible(false);
//            result.setMessage("A déjà bénéficié en " + derniereAnneeBenefice +
//                    ". Les retraités doivent attendre 3 ans entre deux bénéfices. " +
//                    "Prochaine année éligible: " + (derniereAnneeBenefice + 4));
//        }
//
//        result.setDerniereAnneeBenefice(derniereAnneeBenefice);
//        return result;
//    }

    @Override
    @Transactional
    public DossierEstivageEte saveDossierEstivageEte(DossierEstivageEte dossierEstivageEte) throws ElementNotFoundException, CantProceedException {
        // 1. Validation préalable
        if (dossierEstivageEte.getEstivagePrestation() == null || dossierEstivageEte.getEstivagePrestation().getId() == null) {
            throw new ElementNotFoundException("Une prestation doit être associé au dossier");
        }

        Adherent adherent = adherentRepository.findAdherentByMatricule(dossierEstivageEte.getMatricule());
        Adherent adherent2 = adherentRepository.findById(Long.valueOf(dossierEstivageEte.getAdherentId())).orElseThrow(() -> new ElementNotFoundException("Adhérent non trouvé"));
        if (adherent2 != adherent) {
            throw new CantProceedException(" ID et matricule ne concerne pas le même adhérent.");
        }
        EstivagePrestation estivagePrestation = estivagePrestationRepository.findByIdWithLock(dossierEstivageEte.getEstivagePrestation().getId())
                .orElseThrow(() -> new ElementNotFoundException("prestation non trouvé"));

        LocalDate ref = estivagePrestation.getDateRef();
        dossierEstivageEte.setDateRef(estivagePrestation.getDateRef());

        // Vérifications de base
        if (!adherent.getPosition().isDroit() || adherent.getDirection().equalsIgnoreCase("douanes")) {
            throw new ElementNotFoundException("Vous n'avez pas le droit");
        } else if (adherentService.adherentAvecImpayes(adherent.getMatricule())) {
            throw new ElementNotFoundException("Vous avez des impayés");
        } else if (dossierActifsByAdherent(adherent)) {
            throw new ElementNotFoundException("Vous avez déjà une demande en cours");
        }

        // ** VÉRIFICATION DU RIB (sauf pour les DCD) **
        if (!"dcd".equalsIgnoreCase(adherent.getPosition().getType())) {
            String rib = adherent.getRib(); // Assurez-vous que votre entité a un champ rib
            if (rib == null || rib.trim().isEmpty()) {
                throw new ElementNotFoundException("Le RIB est obligatoire pour les adhérents non décédés");
            } else if (!isRibValide(rib)) {
                throw new ElementNotFoundException("Le RIB saisi n'est pas valide. Veuillez vérifier le numéro de compte." + rib);
            } else dossierEstivageEte.setRib(rib);
        }

        // ** NOUVELLE VÉRIFICATION POUR LES RETRAITÉS **
//        int anneeEnCours = ref.getYear();
//        VerificationResult verificationRetraite = verifierEligibiliteRetraite(adherent.getMatricule(), anneeEnCours);
//
//        if (!verificationRetraite.isEligible()) {
//            throw new ElementNotFoundException(verificationRetraite.getMessage());
//        }

        // Suite du traitement...
        if (!estDCD(adherent.getMatricule())) {
            double anciennete = ChronoUnit.DAYS.between(adherent.getDate_entree(), ref) / 365.25;
            dossierEstivageEte.setAnciennete(anciennete);
        }

        if (estDCD(adherent.getMatricule())) {
            dossierEstivageEte.setAge(estivagePrestation.getAgeAyd());
        } else {
            double age = ChronoUnit.DAYS.between(adherent.getDate_naissance(), ref) / 365.25;
            dossierEstivageEte.setAge(age);
        }

        dossierEstivageEte.setNomPrenom(adherent.getNom_prenom_adherent());
        dossierEstivageEte.setNom(adherent.getNom_adherent());
        dossierEstivageEte.setPrenom(adherent.getPrenom_adherent());

        SituationAdherent situationAdherent = situationAdherentRepository.findSituationAdherentByMatricule(adherent.getMatricule());
        dossierEstivageEte.setNbEnfants(situationAdherent.getNbrEnfants());
        dossierEstivageEte.setDateNaissance(adherent.getDate_naissance());
        dossierEstivageEte.setDateRecrutement(adherent.getDate_entree());

        String numeroDossier = genererNumeroDossierEstivageEteUnique(estivagePrestation);
        dossierEstivageEte.setNumeroDossier(numeroDossier);

        PositionAdherent positionAdherent = adherent.getPosition();
        if (estRetraite(adherent.getMatricule())) {
            dossierEstivageEte.setActifRetraite(positionAdherent.getType());
        } else dossierEstivageEte.setActifRetraite("act");

        estivagePrestation.setProchainNumero(estivagePrestation.getProchainNumero() + 1L);
        estivagePrestationRepository.save(estivagePrestation);

        dossierEstivageEte.setDateCreation(new Date());

        if (dossierEstivageEte.getDernierStatut() == null || dossierEstivageEte.getDernierStatut().isEmpty()) {
            dossierEstivageEte.setDernierStatut("ENVOYE");
        }

        if (dossierEstivageEteRepository.existsByNumeroDossier(numeroDossier)) {
            throw new ElementNotFoundException(
                    "Le numéro de dossier " + numeroDossier + " existe déjà, veuillez réessayer"
            );
        }

        dossierEstivageEte.setScore(scoreCalculatorService.calculerScore(dossierEstivageEte, estivagePrestation));

        // Sauvegarder le dossier
        DossierEstivageEte savedDossier = dossierEstivageEteRepository.save(dossierEstivageEte);

        // Créer l'historique
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(savedDossier);
        historique.setNumeroDossier(savedDossier.getNumeroDossier());
        historique.setDateModif(savedDossier.getDateCreation());
        historique.setStatut(savedDossier.getDernierStatut());
        historique.setDetail("Création de dossier");
        historiqueDossierEstivageRepository.save(historique);
        try {
            // Récupérer l'email de l'adhérent
            String userEmail = adherent.getEmail();
            if (userEmail != null && !userEmail.isEmpty()) {
                String userName = adherent.getNom_prenom_adherent();
                emailService.sendDossierCreationConfirmation(
                        userEmail,
                        userName,
                        savedDossier.getNumeroDossier(),
                        savedDossier
                );
            } else {
                log.warn("Pas d'email trouvé pour l'adhérent: {}", adherent.getMatricule());
            }
        } catch (Exception e) {
            // Ne pas bloquer la création du dossier si l'email échoue
            log.error("Erreur lors de l'envoi de l'email de confirmation: {}", e.getMessage());
        }

        return savedDossier;
    }

    /**
     * Valide un RIB selon la formule Excel fournie
     * Format attendu: 24 caractères (3+3+4+6+6+2)
     */
    private boolean isRibValide(String rib) {
        if (rib == null || rib.length() != 24) {
            return false;
        }

        // Vérifier que tous les caractères sont des chiffres
        if (!rib.matches("\\d+")) {
            return false;
        }

        try {
            // Extraire les différentes parties selon la formule Excel
            String partie1 = rib.substring(0, 3);   // AF11(1;3)
            String partie2 = rib.substring(3, 6);   // AF11(4;3)
            String partie3 = rib.substring(6, 10);  // AF11(7;4)
            String partie4 = rib.substring(10, 16); // AF11(11;6)
            String partie5 = rib.substring(16, 22); // AF11(17;6)
            String partie6 = rib.substring(22, 24); // Pour le calcul final

            // Appliquer la formule: =97-MOD(MOD(MOD(MOD(MOD(MOD(CNUM( STXT(AF11;1;3));97)*1000+CNUM(STXT(AF11;4;3));97)*10000+CNUM(STXT(AF11;7;4));97)*1000000+CNUM(STXT(AF11;11;6));97)*1000000+CNUM(STXT(AF11;17;6));97)*100;97)

            long resultat = Long.parseLong(partie1) % 97;
            resultat = (resultat * 1000 + Long.parseLong(partie2)) % 97;
            resultat = (resultat * 10000 + Long.parseLong(partie3)) % 97;
            resultat = (resultat * 1000000 + Long.parseLong(partie4)) % 97;
            resultat = (resultat * 1000000 + Long.parseLong(partie5)) % 97;
            resultat = (resultat * 100) % 97;

            long cleCalculee = 97 - resultat;
            long cleFournie = Long.parseLong(partie6);

            // Vérifier que la clé calculée correspond aux 2 derniers chiffres
            return cleCalculee == cleFournie;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String genererNumeroDossierEstivageEteUnique(EstivagePrestation centreEstivagePrestation) {
        Long numero = centreEstivagePrestation.getProchainNumero();
        String prefixe = centreEstivagePrestation.getCodePrefixe();

        return String.format("%s%05d", prefixe, numero);
    }

    @Override
    public void deleteDossierEstivageEteById(Long id) {
        dossierEstivageEteRepository.deleteById(id);
    }

    @Override
    public List<DossierEstivageEte> getDossierEstivageEtesByAdherent(Integer matricule) {
        return dossierEstivageEteRepository.findDossierEstivageEtesByMatricule(matricule);
    }

    @Override
    public Map<String, Object> calculerStatsBenefices(Integer matricule) {
        SituationAdherent situationAdherent = situationAdherentRepository.findSituationAdherentByMatricule(matricule);
        Integer nbr_enfants = situationAdherent.getNbrEnfants();

        // Récupérer tous les bénéfices de l'adhérent depuis la nouvelle table
        List<BeneficeEstivage> benefices = beneficeEstivageRepository.findBeneficeEstivagesByMatricule(matricule);

        int nombreBenefices = benefices.size();

        // Trouver la dernière année de bénéfice
        Integer derniereAnnee = benefices.stream()
                .map(BeneficeEstivage::getAnnee)
                .max(Integer::compareTo)
                .orElse(null);

        // Préparer la réponse
        Map<String, Object> stats = new HashMap<>();
        stats.put("nbBenefice", nombreBenefices);
        stats.put("anneeDernierBenefice", derniereAnnee);
        stats.put("aJamaisBeneficie", nombreBenefices > 0);
        stats.put("nbEnfants", nbr_enfants);

        // Ajouter le détail des années si demandé
        List<Integer> anneesBenefice = benefices.stream()
                .map(BeneficeEstivage::getAnnee)
                .sorted()
                .collect(Collectors.toList());
        stats.put("anneesBenefice", anneesBenefice);
        stats.put("anneesBenefice", anneesBenefice);

        return stats;
    }

    @Override
    public DossierEstivageEte refuserDossierById(Long id, String motif, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = getDossierEstivageEteById(id);
        dossierEstivageEte.setDernierStatut("REJETE_AVANT_SELECTION");
        dossierEstivageEte.setMotif(motif);
        DossierEstivageEte savedDossier = dossierEstivageEteRepository.save(dossierEstivageEte);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(savedDossier);
        historique.setNumeroDossier(savedDossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(savedDossier.getDernierStatut());
        historique.setDetail(dossierEstivageEte.getMotif());
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
        return savedDossier;
    }

    private boolean dossierActifsByAdherent(Adherent adherent) {
        List<DossierEstivageEte> dossiersAnciens = getDossierEstivageEtesByAdherent(adherent.getMatricule());

        // Récupérer l'année courante
        int anneeCourante = java.time.Year.now().getValue();

        // Vérifier s'il y a une demande en cours (statut différent de TERMINE, ANNULE, REJETE)
        boolean demandeEnCours = dossiersAnciens.stream()
                .anyMatch(d -> {
                    String dernierStatut = d.getDernierStatut(); // ou getStatut() selon votre modèle
                    return !"TERMINE".equals(dernierStatut) &&
                            !"ANNULE".equals(dernierStatut) &&
                            !"VIRE".equals(dernierStatut) &&
                            !"PAYE".equals(dernierStatut) &&
                            !"REJETE_AVANT_SELECTION".equals(dernierStatut) &&
                            !"REJETE".equals(dernierStatut) &&
                            !"REJETE_ADHERENT".equals(dernierStatut) &&
                            !"REJETE_APRES_SELECTION".equals(dernierStatut);
                });

        // Vérifier s'il a déjà bénéficié cette année
        boolean dejaBeneficieCetteAnnee = dossiersAnciens.stream()
                .anyMatch(d ->
                        d.getAnnee() == anneeCourante &&
                                !"ANNULE".equals(d.getDernierStatut()) &&
                                !"REJETE_AVANT_SELECTION".equals(d.getDernierStatut()) &&
                                !"REJETE".equals(d.getDernierStatut()) &&
                                !"REJETE_ADHERENT".equals(d.getDernierStatut()) &&
                                !"REJETE_APRES_SELECTION".equals(d.getDernierStatut())
                );

        return demandeEnCours || dejaBeneficieCetteAnnee;
    }

    @Override
    public DossierEstivageEte annulerDossierPourAdherentById(Long id, String motif) throws CantProceedException, ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = getDossierEstivageEteById(id);
        List<DossierEstivageEte> dossierEstivageEtes = dossierEstivageEteRepository.findByAnneeAndMatriculeAndDernierStatutIn(dossierEstivageEte.getAnnee(), dossierEstivageEte.getMatricule(), Collections.singletonList("REJETE_ADHERENT"));
        if (dossierEstivageEte.getEstivagePrestation().getMaxRejetAdherent() <= dossierEstivageEtes.size()) {
            throw new CantProceedException("Impossible de rejeter ce dossier, maximum atteint.");
        }
        dossierEstivageEte.setDernierStatut("REJETE_ADHERENT");
        dossierEstivageEte.setMotif(motif);
        DossierEstivageEte savedDossier = dossierEstivageEteRepository.save(dossierEstivageEte);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(savedDossier);
        historique.setNumeroDossier(savedDossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(savedDossier.getDernierStatut());
        historique.setDetail(dossierEstivageEte.getMotif());
        historiqueDossierEstivageRepository.save(historique);
        return savedDossier;
    }

    @Override
    public DossierEstivageEte viserDossier(Long id, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = getDossierEstivageEteById(id);
        dossierEstivageEte.setDernierStatut("VISE");
        DossierEstivageEte savedDossier = dossierEstivageEteRepository.save(dossierEstivageEte);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(savedDossier);
        historique.setNumeroDossier(savedDossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(savedDossier.getDernierStatut());
        historique.setDetail("Dossier visé");
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
        return savedDossier;
    }

    @Override
    public DossierEstivageEte getByNumeroDossier(String numero) {
        return dossierEstivageEteRepository.findDossierEstivageEteByNumeroDossier(numero);
    }

    @Override
    public void rejeterSansBenefice(Long id, String motif, MultipartFile fichier, String auteur) {
        DossierEstivageEte dossier = dossierEstivageEteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dossier introuvable : " + id));

        // Sauvegarder le fichier sur disque
        String nomFichier = saveJustificatif(dossier.getNumeroDossier(), fichier);

        dossier.setDernierStatut("REJET_SANS_BENEFICE");
        dossier.setMotif(motif);
        dossier.setCheminJustificatifRejet(nomFichier);
        dossierEstivageEteRepository.save(dossier);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossier.getDernierStatut());
        historique.setDetail("Dossier rejeté sans bénéfice");
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
    }

    @Override
    public void rejeterAvecBenefice(Long id, String motif, MultipartFile fichier, String auteur) {
        DossierEstivageEte dossier = dossierEstivageEteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dossier introuvable : " + id));

        // Sauvegarder le fichier sur disque
        String nomFichier = saveJustificatif(dossier.getNumeroDossier(), fichier);

        dossier.setDernierStatut("REJET_AVEC_BENEFICE");
        dossier.setMotif(motif);
        dossier.setCheminJustificatifRejet(nomFichier);
        dossierEstivageEteRepository.save(dossier);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossier.getDernierStatut());
        historique.setDetail("Dossier rejeté avec bénéfice");
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
    }

    @Override
    public void uploadJustifPaiement(Long id, MultipartFile file) {
        try {
            String uploadDirJustif = uploadDir + "justificatifs-paiement/";
            Path uploadPath = Paths.get(uploadDirJustif);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            DossierEstivageEte dossier = dossierEstivageEteRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Dossier introuvable : " + id));


            String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String nomFichier = "justif_paiement_" + dossier.getNumeroDossier() + "_" + System.currentTimeMillis() + "." + extension;
            Path cheminFichier = uploadPath.resolve(nomFichier);

            Files.copy(file.getInputStream(), cheminFichier, StandardCopyOption.REPLACE_EXISTING);

            dossier.setJustifPaiement(nomFichier);
            dossierEstivageEteRepository.save(dossier);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde du justificatif", e);
        }
    }

    @Override
    public DossierEstivageEte extournerDossierEstivageEte(Long id, String motif, MultipartFile justificatif, String auteur)
            throws ElementNotFoundException, IOException {

        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("La raison de l'extourne est obligatoire");
        }
        if (justificatif == null || justificatif.isEmpty()) {
            throw new IllegalArgumentException("Le justificatif est obligatoire");
        }
        String contentType = justificatif.getContentType();
        if (contentType == null || !List.of("application/pdf", "image/jpeg", "image/png").contains(contentType)) {
            throw new IllegalArgumentException("Format de fichier non autorisé");
        }

        DossierEstivageEte dossier = getDossierEstivageEteById(id);
        String uploadExtournePath = uploadDir + "extourne/";
        // Stockage du fichier (nom généré, jamais le nom d'origine)
        String extension = contentType.equals("application/pdf") ? ".pdf"
                : contentType.equals("image/png") ? ".png" : ".jpg";
        Path dossierCible = Paths.get(uploadExtournePath);            // @Value à définir
        Files.createDirectories(dossierCible);
        String nomFichier = "extourne_" + dossier.getNumeroDossier() + "_" + UUID.randomUUID() + extension;
        Files.copy(justificatif.getInputStream(), dossierCible.resolve(nomFichier), StandardCopyOption.REPLACE_EXISTING);

        dossier.setDernierStatut("VISE");
        dossier.setExtourne(true);
        dossier.setExtourneMotif(motif.trim());
        dossier.setExtourneJustif(nomFichier);
        dossier = dossierEstivageEteRepository.save(dossier);

        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut("EXTOURNE");
        historique.setDetail("Dossier extourné. Motif : " + motif.trim());
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);

        return dossier;
    }


    private String saveJustificatif(String numero, MultipartFile fichier) {
        try {
            String uploadDirjustif = uploadDir + "justificatifs-rejet/";
            Path uploadPath = Paths.get(uploadDirjustif);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String extension = StringUtils.getFilenameExtension(fichier.getOriginalFilename());
            String nomFichier = "rejet_" + numero + "_" + System.currentTimeMillis() + "." + extension;
            Path cheminFichier = uploadPath.resolve(nomFichier);

            Files.copy(fichier.getInputStream(), cheminFichier, StandardCopyOption.REPLACE_EXISTING);

            return nomFichier;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde du justificatif", e);
        }
    }
}
