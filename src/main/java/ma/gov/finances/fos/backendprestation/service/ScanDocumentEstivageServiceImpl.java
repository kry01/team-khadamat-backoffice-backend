package ma.gov.finances.fos.backendprestation.service;


import com.fasterxml.jackson.databind.ObjectMapper;

import ma.gov.finances.fos.backendprestation.dto.FactureEstivageScanDTO;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Devise;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import ma.gov.finances.fos.backendprestation.model.FactureEstivageScan;
import ma.gov.finances.fos.backendprestation.model.HistoriqueDossierEstivageEte;
import ma.gov.finances.fos.backendprestation.repository.DeviseRepository;
import ma.gov.finances.fos.backendprestation.repository.DossierEstivageEteRepository;
import ma.gov.finances.fos.backendprestation.repository.FactureEstivageScanRepository;
import ma.gov.finances.fos.backendprestation.repository.HistoriqueDossierEstivageEteRepository;
import ma.gov.finances.fos.backendprestation.util.FileValidationUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScanDocumentEstivageServiceImpl implements ScanDocumentEstivageService {

    // Adapter selon les valeurs réelles de votre enum/constantes de statut dossier
    private static final List<String> STATUTS_ELIGIBLES_PHASE5 = List.of("SELECTIONNE", "REJETE_POUR_RESCAN");
    private static final String STATUT_CIBLE = "DOCS_ENVOYES";

    private static final double PLAFOND_MONTANT_NUITEE = 500.0;
    private static final int PLAFOND_JOURS_TOTAL = 7;
    private static final double PLAFOND_MONTANT_TOTAL_REMBOURSE = 3500.0;
    private static final List<String> STATUTS_MODIFIABLES = List.of("DOCS_ENVOYES", "RESCAN");

    @Value("${upload.scan-documents.path}")
    private String uploadDir;
    private final DossierEstivageEteRepository dossierRepository;
    private final FactureEstivageScanRepository factureScanRepository;
    private final HistoriqueDossierEstivageEteRepository historiqueDossierEstivageRepository;
    private final ObjectMapper objectMapper;

    private final DeviseRepository deviseRepository;

    public ScanDocumentEstivageServiceImpl(DossierEstivageEteRepository dossierRepository, FactureEstivageScanRepository factureScanRepository, HistoriqueDossierEstivageEteRepository historiqueDossierEstivageRepository, ObjectMapper objectMapper, DeviseRepository deviseRepository) {
        this.dossierRepository = dossierRepository;
        this.factureScanRepository = factureScanRepository;
        this.historiqueDossierEstivageRepository = historiqueDossierEstivageRepository;
        this.objectMapper = objectMapper;
        this.deviseRepository = deviseRepository;
    }

    @Transactional
    @Override
    public DossierEstivageEte soumettreScanDocuments(Long dossierId, String facturesJson, MultipartFile file) {
        DossierEstivageEte dossier = dossierRepository.findById(dossierId).orElseThrow(() -> new IllegalArgumentException("Dossier introuvable."));

        if (!STATUTS_ELIGIBLES_PHASE5.contains(dossier.getDernierStatut())) {
            throw new IllegalStateException("Ce dossier n'est pas éligible à l'envoi de justificatifs pour le moment.");
        }

        List<FactureEstivageScanDTO> factures = parserFactures(facturesJson);
        if (factures.isEmpty()) {
            throw new IllegalArgumentException("Veuillez déclarer au moins une facture.");
        }
        for (FactureEstivageScanDTO f : factures) {
            if (!f.estValide()) {
                throw new IllegalArgumentException("Une ou plusieurs factures contiennent des informations invalides.");
            }
        }

        // Validation stricte du fichier (extension, MIME, signature binaire)
        FileValidationUtil.validerFichierFactures(file);

        // Si l'adhérent resoumet après un rejet, on repart d'une liste propre
        factureScanRepository.deleteByDossierId(dossierId);

        int ordre = 1;
        List<FactureEstivageScan> entitesAEnregistrer = new ArrayList<>();
        for (FactureEstivageScanDTO f : factures) {
            Devise devise = recupererDevise(f.getDevise());
            entitesAEnregistrer.add(new FactureEstivageScan(
                    dossier, f.getDateEntree(), f.getDateDepart(),
                    f.getMontantParNuitee(), f.getDevise(), devise.getTauxChange(), ordre++
            ));
        }
        appliquerLogiqueRemboursement(entitesAEnregistrer);
        factureScanRepository.saveAll(entitesAEnregistrer);
        try {
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String extension = "";

            String originalName = file.getOriginalFilename();
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }

            String fileName = String.format("scan-doc-remb-%s-%s%s", dossier.getNumeroDossier(), dossier.getMatricule(), extension);

            Path destination = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            dossier.setScanFacturesDocument(fileName);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement du document.", e);
        }

        dossier.setDernierStatut(STATUT_CIBLE);
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossier.getDernierStatut());
        historique.setDetail("Documents de facturation envoyés");
        historiqueDossierEstivageRepository.save(historique);
        return dossierRepository.save(dossier);
    }

    @Override
    public List<FactureEstivageScanDTO> getFactureScanByDossier(Long dossierId) {
        DossierEstivageEte dossier = dossierRepository.findById(dossierId).orElseThrow(() -> new IllegalArgumentException("Dossier introuvable."));

        List<FactureEstivageScan> factures;
        if (dossier.getDernierStatut().equals("VIRE") || dossier.getDernierStatut().equals("VISE") || dossier.getDernierStatut().equals("VALIDE") || dossier.getDernierStatut().equals("RESCAN")) {
            factures = factureScanRepository.findByDossierIdAndValideTrueOrderByOrdreAsc(dossierId);
        } else factures = factureScanRepository.findByDossierIdOrderByOrdreAsc(dossierId);
        return factures.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public DossierEstivageEte rejeterPourRescan(Long id, String motif, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = dossierRepository.findById(id).orElseThrow(() -> new ElementNotFoundException("Aucun dossier trouvé"));
        dossierEstivageEte.setDernierStatut("REJET_POUR_RESCAN");
        dossierEstivageEte.setMotif(motif);

        List<FactureEstivageScan> factures = factureScanRepository.findByDossierIdOrderByOrdreAsc(id);

        for (FactureEstivageScan f : factures) {
            f.setValide(false);
            factureScanRepository.save(f);
        }

        // Renommage du fichier scan existant en ajoutant le suffixe "_rejete"
        renommerFichierScanRejete(dossierEstivageEte);

        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossierEstivageEte);
        historique.setNumeroDossier(dossierEstivageEte.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossierEstivageEte.getDernierStatut());
        historique.setDetail("Dossier rejeté pour rescan. Motif : "+motif);
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
        return dossierRepository.save(dossierEstivageEte);
    }

    @Override
    public DossierEstivageEte rejetDefinitif(Long id, String motif, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = dossierRepository.findById(id).orElseThrow(() -> new ElementNotFoundException("Aucun dossier trouvé"));
        dossierEstivageEte.setDernierStatut("REJET_DEFINITIF");
        dossierEstivageEte.setMotif(motif);

        List<FactureEstivageScan> factures = factureScanRepository.findByDossierIdOrderByOrdreAsc(id);

        for (FactureEstivageScan f : factures) {
            f.setValide(false);
            factureScanRepository.save(f);
        }

        // Renommage du fichier scan existant en ajoutant le suffixe "_rejete"
        renommerFichierScanRejete(dossierEstivageEte);

        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossierEstivageEte);
        historique.setNumeroDossier(dossierEstivageEte.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossierEstivageEte.getDernierStatut());
        historique.setDetail("Dossier rejeté définitivement");
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
        return dossierRepository.save(dossierEstivageEte);
    }

    @Override
    public DossierEstivageEte validerFacturationDossier(Long id, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossierEstivageEte = dossierRepository.findById(id).orElseThrow(() -> new ElementNotFoundException("Aucun dossier trouvé"));
        dossierEstivageEte.setDernierStatut("VALIDE");

        List<FactureEstivageScan> factures = factureScanRepository.findByDossierIdAndValideTrueOrderByOrdreAsc(id);
        double montantVire = 0;
        for (FactureEstivageScan f : factures) {
            montantVire += f.getMontantRembourse() * f.getNbJoursRembourse();
        }
        montantVire = Math.round(montantVire * 100.0) / 100.0;
        dossierEstivageEte.setMontantVire(montantVire);

        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossierEstivageEte);
        historique.setNumeroDossier(dossierEstivageEte.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossierEstivageEte.getDernierStatut());
        historique.setDetail("Données de facturation Validées");
        historique.setAuteur(auteur);
        historiqueDossierEstivageRepository.save(historique);
        return dossierRepository.save(dossierEstivageEte);
    }

    private void renommerFichierScanRejete(DossierEstivageEte dossier) {
        String ancienNom = dossier.getScanFacturesDocument();
        if (ancienNom == null || ancienNom.isBlank()) {
            return; // pas de fichier à renommer
        }

        Path uploadPath = Paths.get(uploadDir);
        Path ancienChemin = uploadPath.resolve(ancienNom);

        if (!Files.exists(ancienChemin)) {
            // Fichier introuvable sur disque : on ne bloque pas le rejet pour autant
            return;
        }

        String nomSansExtension = ancienNom;
        String extension = "";
        int pointIndex = ancienNom.lastIndexOf('.');
        if (pointIndex >= 0) {
            nomSansExtension = ancienNom.substring(0, pointIndex);
            extension = ancienNom.substring(pointIndex);
        }

        String nouveauNom = nomSansExtension + "_rejete" + extension;
        Path nouveauChemin = uploadPath.resolve(nouveauNom);

        try {
            Files.move(ancienChemin, nouveauChemin, StandardCopyOption.REPLACE_EXISTING);
            dossier.setScanFacturesDocument(nouveauNom);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du renommage du document scanné.", e);
        }
    }

    private FactureEstivageScanDTO toDTO(FactureEstivageScan entite) {
        FactureEstivageScanDTO dto = new FactureEstivageScanDTO();
        dto.setId(entite.getId()); // AJOUT
        dto.setDateEntree(entite.getDateEntree());
        dto.setDateDepart(entite.getDateDepart());
        dto.setMontantParNuitee(entite.getMontantParNuitee());
        dto.setMontantRembourse(entite.getMontantRembourse());
        dto.setNbJoursRembourse(entite.getNbJoursRembourse());
        dto.setValide(entite.isValide());
        dto.setDevise(entite.getDevise());
        return dto;
    }

    private List<FactureEstivageScanDTO> parserFactures(String facturesJson) {
        try {
            return objectMapper.readValue(facturesJson, objectMapper.getTypeFactory().constructCollectionType(List.class, FactureEstivageScanDTO.class));
        } catch (IOException e) {
            throw new IllegalArgumentException("Le format des factures envoyées est invalide.");
        }
    }

    private void appliquerLogiqueRemboursement(List<FactureEstivageScan> factures) {

        if (factures == null || factures.isEmpty()) {
            throw new IllegalArgumentException("Impossible de calculer le remboursement : " + "aucune facture fournie.");
        }

        /*
         * Vérification de toutes les données avant tout calcul.
         */
        for (FactureEstivageScan f : factures) {

            if (f == null) {
                throw new IllegalArgumentException("Une facture est invalide.");
            }

            if (f.getDateEntree() == null) {
                throw new IllegalArgumentException("La date d'entrée est obligatoire pour la facture #" + f.getOrdre() + ".");
            }
            if (f.getDevise() == null || f.getDevise().isBlank() || f.getTauxChange() == null) {
                throw new IllegalArgumentException("La devise est obligatoire pour la facture #" + f.getOrdre() + ".");
            }

            if (f.getDateDepart() == null) {
                throw new IllegalArgumentException("La date de départ est obligatoire pour la facture #" + f.getOrdre() + ".");

            }

            if (!f.getDateDepart().isAfter(f.getDateEntree())) {
                throw new IllegalArgumentException("La date de départ doit être strictement après " + "la date d'entrée pour la facture #" + f.getOrdre() + ".");
            }

            if (f.getMontantParNuitee() == null) {
                throw new IllegalArgumentException("Le montant par nuitée est obligatoire pour la facture #" + f.getOrdre() + ".");
            }

            double montant = f.getMontantParNuitee();

            if (!Double.isFinite(montant) || montant <= 0) {
                throw new IllegalArgumentException("Le montant par nuitée est invalide pour la facture #" + f.getOrdre() + ".");
            }
        }

        /*
         * Vérification des chevauchements au niveau de la méthode
         * de calcul également.
         */
        for (int i = 0; i < factures.size(); i++) {

            FactureEstivageScan a = factures.get(i);

            for (int j = i + 1; j < factures.size(); j++) {

                FactureEstivageScan b = factures.get(j);

                boolean chevauchement = a.getDateEntree().isBefore(b.getDateDepart()) && b.getDateEntree().isBefore(a.getDateDepart());

                if (chevauchement) {
                    throw new IllegalArgumentException("Les périodes des factures #" + a.getOrdre() + " et #" + b.getOrdre() + " se chevauchent.");
                }
            }
        }

        /*
         * Tri par montant décroissant.
         */
        List<FactureEstivageScan> facturesTrieesParMontant = new ArrayList<>(factures);

        facturesTrieesParMontant.sort(
                Comparator.comparingDouble((FactureEstivageScan f) -> f.getMontantParNuitee() * f.getTauxChange()).reversed()
        );
        int joursRestants = PLAFOND_JOURS_TOTAL;
        double montantTotalRembourse = 0.0;

        for (FactureEstivageScan f : facturesTrieesParMontant) {

            long nbNuits = ChronoUnit.DAYS.between(f.getDateEntree(), f.getDateDepart());

            /*
             * Protection supplémentaire.
             */
            if (nbNuits <= 0) {
                throw new IllegalStateException("Le nombre de nuits calculé est invalide " + "pour la facture #" + f.getOrdre() + ".");
            }

            double montantParNuiteeMAD = f.getMontantParNuitee() * f.getTauxChange();
            double montantRembourseNuitee = montantParNuiteeMAD * 0.5;

            if (!Double.isFinite(montantRembourseNuitee) || montantRembourseNuitee < 0) {
                throw new IllegalStateException("Le montant remboursable calculé est invalide " + "pour la facture #" + f.getOrdre() + ".");
            }

            if (montantRembourseNuitee > PLAFOND_MONTANT_NUITEE) {
                montantRembourseNuitee = PLAFOND_MONTANT_NUITEE;
            }
            montantRembourseNuitee = Math.round(montantRembourseNuitee * 100.0) / 100.0;

            long nbJoursRembourse = Math.min(nbNuits, joursRestants);

            /*
             * Si le plafond de jours est atteint,
             * les factures suivantes ne sont plus remboursées.
             */
            if (joursRestants <= 0) {
                nbJoursRembourse = 0;
            }

            joursRestants -= (int) nbJoursRembourse;

            double montantFactureRembourse = montantRembourseNuitee * nbJoursRembourse;

            if (!Double.isFinite(montantFactureRembourse)) {
                throw new IllegalStateException("Le montant remboursable calculé est invalide " + "pour la facture #" + f.getOrdre() + ".");
            }

            montantTotalRembourse += montantFactureRembourse;

            /*
             * Contrôle immédiat du plafond global.
             */
            if (montantTotalRembourse > PLAFOND_MONTANT_TOTAL_REMBOURSE) {

                throw new IllegalStateException("Le montant total remboursable (" + montantTotalRembourse + " Dhs) dépasse le plafond autorisé de " + PLAFOND_MONTANT_TOTAL_REMBOURSE + " Dhs.");
            }
            double montantTotalVire = Math.round(montantRembourseNuitee * 100.0) / 100.0;
            f.setMontantRembourse(Math.round(montantTotalVire));
            f.setNbJoursRembourse(nbJoursRembourse);
        }
    }

    private void validerFacturesPourModification(List<FactureEstivageScanDTO> facturesModifiees, List<FactureEstivageScan> facturesActives) {

        if (facturesModifiees == null || facturesModifiees.isEmpty()) {
            throw new IllegalArgumentException("Aucune facture à modifier.");
        }


        if (facturesActives == null || facturesActives.isEmpty()) {
            throw new IllegalStateException("Aucune facture active trouvée pour ce dossier.");
        }


        /*
         * Vérification des doublons d'identifiants dans la requête.
         */
        Set<Long> idsRecus = new HashSet<>();

        for (FactureEstivageScanDTO dto : facturesModifiees) {

            if (dto == null) {
                throw new IllegalArgumentException("Une facture reçue est invalide.");
            }

            if (dto.getId() == null) {
                throw new IllegalArgumentException("Identifiant de facture manquant pour une modification.");
            }

            if (!idsRecus.add(dto.getId())) {
                throw new IllegalArgumentException("La facture #" + dto.getId() + " apparaît plusieurs fois dans la demande.");
            }

        }

        /*
         * Toutes les factures actives doivent être présentes
         * dans la demande de modification.
         */
        Set<Long> idsActifs = facturesActives.stream().map(FactureEstivageScan::getId).collect(Collectors.toSet());

        if (!idsRecus.equals(idsActifs)) {
            Set<Long> manquants = new HashSet<>(idsActifs);
            manquants.removeAll(idsRecus);

            Set<Long> inconnus = new HashSet<>(idsRecus);
            inconnus.removeAll(idsActifs);

            StringBuilder message = new StringBuilder("La liste des factures à modifier est incohérente.");

            if (!manquants.isEmpty()) {
                message.append(" Factures manquantes : ").append(manquants).append(".");
            }

            if (!inconnus.isEmpty()) {
                message.append(" Factures inconnues : ").append(inconnus).append(".");
            }

            throw new IllegalArgumentException(message.toString());
        }

        /*
         * Map pour vérifier facilement l'appartenance au dossier.
         */
        Map<Long, FactureEstivageScan> facturesParId = facturesActives.stream().collect(Collectors.toMap(FactureEstivageScan::getId, f -> f));

        /*
         * Validation individuelle.
         */
        for (FactureEstivageScanDTO dto : facturesModifiees) {

            FactureEstivageScan facture = facturesParId.get(dto.getId());

            if (facture == null) {
                throw new IllegalArgumentException("La facture #" + dto.getId() + " n'appartient pas aux factures actives de ce dossier.");
            }

            if (dto.getDateEntree() == null) {
                throw new IllegalArgumentException("La date d'entrée est obligatoire pour la facture #" + facture.getOrdre() + ".");
            }

            if (dto.getDateDepart() == null) {
                throw new IllegalArgumentException("La date de départ est obligatoire pour la facture #" + facture.getOrdre() + ".");
            }
            if (dto.getDevise() == null || dto.getDevise().isBlank()) {
                throw new IllegalArgumentException("La devise est obligatoire pour la facture #" + facture.getOrdre() + ".");
            }

            /*
             * La date de départ doit être STRICTEMENT après
             * la date d'entrée.
             */
            if (!dto.getDateDepart().isAfter(dto.getDateEntree())) {
                throw new IllegalArgumentException("La date de départ doit être strictement après " + "la date d'entrée pour la facture #" + facture.getOrdre() + ".");
            }

            /*
             * Validation du montant.
             */
            if (dto.getMontantParNuitee() == null) {
                throw new IllegalArgumentException("Le montant par nuitée est obligatoire pour la facture #" + facture.getOrdre() + ".");
            }

            double montant = dto.getMontantParNuitee();

            if (!Double.isFinite(montant)) {
                throw new IllegalArgumentException("Le montant par nuitée est invalide pour la facture #" + facture.getOrdre() + ".");
            }

            if (montant <= 0) {
                throw new IllegalArgumentException("Le montant par nuitée doit être strictement positif " + "pour la facture #" + facture.getOrdre() + ".");
            }

            /*
             * Protection supplémentaire contre une valeur
             * démesurément grande.
             *
             * À adapter si ton application possède un plafond métier
             * spécifique pour le prix d'une nuitée.
             */
            if (montant > 1_000_000) {
                throw new IllegalArgumentException("Le montant par nuitée est trop élevé pour la facture #" + facture.getOrdre() + ".");
            }
        }

        /*
         * Validation des chevauchements.
         *
         * Exemple AUTORISÉ :
         *
         * Facture 1 : 01/07 -> 05/07
         * Facture 2 : 05/07 -> 10/07
         *
         * Exemple INTERDIT :
         *
         * Facture 1 : 01/07 -> 06/07
         * Facture 2 : 05/07 -> 10/07
         */
        for (int i = 0; i < facturesModifiees.size(); i++) {

            FactureEstivageScanDTO factureA = facturesModifiees.get(i);

            for (int j = i + 1; j < facturesModifiees.size(); j++) {

                FactureEstivageScanDTO factureB = facturesModifiees.get(j);

                boolean chevauchement = factureA.getDateEntree().isBefore(factureB.getDateDepart()) && factureB.getDateEntree().isBefore(factureA.getDateDepart());

                if (chevauchement) {

                    FactureEstivageScan fA = facturesParId.get(factureA.getId());

                    FactureEstivageScan fB = facturesParId.get(factureB.getId());

                    throw new IllegalArgumentException("Chevauchement de périodes entre les factures #" + fA.getOrdre() + " (" + factureA.getDateEntree() + "  ->  " + factureA.getDateDepart() + ") et #" + fB.getOrdre() + " (" + factureB.getDateEntree() + "  ->  " + factureB.getDateDepart() + "). " + "La date de départ d'une facture peut être " + "égale à la date d'entrée d'une autre, " + "mais les périodes ne peuvent pas se chevaucher.");
                }
            }
        }
    }


    @Override
    @Transactional
    public List<FactureEstivageScanDTO> modifierFacturesScan(Long dossierId, List<FactureEstivageScanDTO> facturesModifiees, String auteur) throws ElementNotFoundException {
        DossierEstivageEte dossier = dossierRepository.findById(dossierId).orElseThrow(() -> new ElementNotFoundException("Aucun dossier trouvé"));

        if (!STATUTS_MODIFIABLES.contains(dossier.getDernierStatut())) {
            throw new IllegalStateException("La facturation de ce dossier ne peut plus être modifiée dans son état actuel (" + dossier.getDernierStatut() + ").");
        }

        // On ne travaille que sur les factures actives (les invalidées d'un ancien rescan ne sont pas concernées)
        // On ne travaille que sur les factures actives
        List<FactureEstivageScan> facturesActives = factureScanRepository.findByDossierIdAndValideTrueOrderByOrdreAsc(dossierId);

        Map<Long, FactureEstivageScan> facturesParId = facturesActives.stream().collect(Collectors.toMap(FactureEstivageScan::getId, f -> f));

        // Validation complète AVANT toute modification
        validerFacturesPourModification(facturesModifiees, facturesActives);

        // Snapshot AVANT modification
        Map<Long, FactureEstivageScanDTO> avant = new HashMap<>();

        for (FactureEstivageScan f : facturesActives) {
            FactureEstivageScanDTO snap = new FactureEstivageScanDTO();

            snap.setDateEntree(f.getDateEntree());
            snap.setDateDepart(f.getDateDepart());
            snap.setMontantParNuitee(f.getMontantParNuitee());
            snap.setMontantRembourse(f.getMontantRembourse());
            snap.setNbJoursRembourse(f.getNbJoursRembourse());
            snap.setDevise(f.getDevise());
            avant.put(f.getId(), snap);
        }

        boolean auMoinsUnChangement = false;

        // À ce stade, toutes les données sont validées
        for (FactureEstivageScanDTO dto : facturesModifiees) {
            FactureEstivageScan facture = facturesParId.get(dto.getId());
            Devise devise = recupererDevise(dto.getDevise());

            if (!facture.getDateEntree().equals(dto.getDateEntree())
                    || !facture.getDateDepart().equals(dto.getDateDepart())
                    || !facture.getMontantParNuitee().equals(dto.getMontantParNuitee())
                    || !facture.getDevise().equals(dto.getDevise())) {
                auMoinsUnChangement = true;
            }

            facture.setDateEntree(dto.getDateEntree());
            facture.setDateDepart(dto.getDateDepart());
            facture.setMontantParNuitee(dto.getMontantParNuitee());
            facture.setDevise(dto.getDevise());
            facture.setTauxChange(devise.getTauxChange()); // taux réactualisé à cet instant
        }
        if (!auMoinsUnChangement) {
            return getFactureScanByDossier(dossierId);
        }

        // Recalcul global, sur les mêmes bases que la soumission initiale
        appliquerLogiqueRemboursement(facturesActives);
        factureScanRepository.saveAll(facturesActives);

        // Construction du détail d'historique (avant  ->  après, brut ET recalculé)
        StringBuilder detail = new StringBuilder();
        for (FactureEstivageScan f : facturesActives) {
            FactureEstivageScanDTO av = avant.get(f.getId());
            StringBuilder ligne = new StringBuilder();

            if (!av.getDateEntree().equals(f.getDateEntree())) {
                ligne.append(String.format("dateEntree %s -> %s; ", av.getDateEntree(), f.getDateEntree()));
            }
            if (!av.getDateDepart().equals(f.getDateDepart())) {
                ligne.append(String.format("dateDepart %s -> %s; ", av.getDateDepart(), f.getDateDepart()));
            }
            if (!av.getMontantParNuitee().equals(f.getMontantParNuitee())) {
                ligne.append(String.format("montantParNuitee %.2f -> %.2f; ", av.getMontantParNuitee(), f.getMontantParNuitee()));
            }
            if (av.getMontantRembourse() != f.getMontantRembourse()) {
                ligne.append(String.format("montantRembourse (recalculé) %.2f -> %.2f; ", av.getMontantRembourse(), f.getMontantRembourse()));
            }
            if (av.getNbJoursRembourse() != f.getNbJoursRembourse()) {
                ligne.append(String.format("nbJoursRembourse (recalculé) %.0f -> %.0f; ", av.getNbJoursRembourse(), f.getNbJoursRembourse()));
            }
            if (!av.getDevise().equals(f.getDevise())) {
                ligne.append(String.format("devise %s -> %s; ", av.getDevise(), f.getDevise()));
            }

            if (ligne.length() > 0) {
                detail.append("Facture #").append(f.getOrdre()).append(" (").append(ligne).append(") | ");
            }
        }

        // Si le dossier a déjà été validé pour facturation, on recalcule le montant à virer
        if (List.of("VALIDE", "VISE").contains(dossier.getDernierStatut())) {
            double montantVire = facturesActives.stream().mapToDouble(f -> f.getMontantRembourse() * f.getNbJoursRembourse()).sum();
            montantVire = Math.round(montantVire * 100.0) / 100.0;
            dossier.setMontantVire(montantVire);
        }
        dossierRepository.save(dossier);

        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut("Modification des données");
        historique.setDetail("Modification des données de facturation : " + detail);
        historique.setAuteur(auteur);

        historiqueDossierEstivageRepository.save(historique);

        return getFactureScanByDossier(dossierId);
    }

    private Devise recupererDevise(String codeDevise) {
        return deviseRepository.findByCodeIgnoreCase(codeDevise)
                .orElseThrow(() -> new IllegalArgumentException("Devise inconnue ou non enregistrée : " + codeDevise));
    }
}