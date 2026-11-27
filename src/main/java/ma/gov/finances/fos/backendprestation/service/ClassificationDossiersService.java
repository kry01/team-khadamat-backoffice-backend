package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.*;
import ma.gov.finances.fos.backendprestation.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ClassificationDossiersService {

    @Autowired
    private DossierEstivageEteRepository dossierRepository;

    @Autowired
    private CentreEstivageRepository centreRepository;

    @Autowired
    private ChoixEstivageEteRepository choixRepository;

    @Autowired
    private FactureRepository factureRepository;

    @Autowired
    private AdherentService adherentService;

    @Autowired
    private HistoriqueDossierEstivageEteRepository historiqueDossierEstivageRepository;


    /**
     * Point d'entrée principal - Lance la classification pour une année donnée
     */
    @Transactional
    public ClassificationResult classifierDossiers(int annee, boolean appliquerChangements) {
        System.out.println("=== DÉBUT DE LA CLASSIFICATION POUR L'ANNÉE " + annee + " ===");

        // 1. Récupérer tous les dossiers de l'année avec statut approprié
        List<DossierEstivageEte> dossiers = dossierRepository.findByAnneeAndDernierStatutIn(
                annee,
                Arrays.asList("EN_ATTENTE", "CHOIX_ENREGISTRES", "EN_COURS", "ENVOYE")
        );

        System.out.println("Nombre de dossiers à traiter: " + dossiers.size());

        // 2. Initialiser les résultats
        ClassificationResult result = new ClassificationResult(annee);
        result.setTotalDossiers(dossiers.size());

        // 3. Charger les disponibilités
        Map<Long, CentreDisponibilite> disponibilitesCentres = chargerDisponibilitesCentres(annee);
        Map<Long, FactureDisponibilite> disponibilitesFactures = chargerDisponibilitesFactures(annee);

        // 4. Classifier TOUS les dossiers ensemble (plus de séparation)
        classifierTousDossiers(dossiers, disponibilitesCentres, disponibilitesFactures, result, appliquerChangements);

        // 5. Marquer les dossiers non sélectionnés
        marquerDossiersNonSelectionnes(result, appliquerChangements);

        System.out.println("=== FIN DE LA CLASSIFICATION ===");
        System.out.println("Dossiers traités avec succès: " + result.getDossiersTraites());
        System.out.println("Dossiers sélectionnés: " + result.getDossiersSelectionnes());
        System.out.println("Dossiers rejetés: " + result.getDossiersAttente());
        return result;
    }

    /**
     * Charge les disponibilités des centres (nombre de places par centre)
     */
    private Map<Long, CentreDisponibilite> chargerDisponibilitesCentres(int annee) {
        Map<Long, CentreDisponibilite> disponibilites = new HashMap<>();
        List<CentreEstivage> centres = centreRepository.findByDisponible(true);

        for (CentreEstivage centre : centres) {
            CentreDisponibilite dispo = new CentreDisponibilite();
            dispo.setCentreId(centre.getId());
            dispo.setNom(centre.getNom());

            // Quotas par catégorie
            dispo.setQuotaRetraites(centre.getRetraite());
            dispo.setQuotaActifs(centre.getActif());

            // Compter les attributions déjà faites
            List<DossierEstivageEte> dossiersAttribues = dossierRepository
                    .findByAnneeAndCentreSelectionne(annee, centre.getId());

            long retraitesAttribues = dossiersAttribues.stream()
                    .filter(d -> estRetraite(d.getMatricule())).count();
            long actifsAttribues = dossiersAttribues.stream()
                    .filter(d -> !estRetraite(d.getMatricule())).count();

            dispo.setRetraitesAttribues((int) retraitesAttribues);
            dispo.setActifsAttribues((int) actifsAttribues);

            disponibilites.put(centre.getId(), dispo);
        }
        return disponibilites;
    }

    /**
     * Charge les disponibilités des factures
     */
    private Map<Long, FactureDisponibilite> chargerDisponibilitesFactures(int annee) {
        Map<Long, FactureDisponibilite> disponibilites = new HashMap<>();

        List<Facture> factures = factureRepository.findByAnneeAndActifTrue(annee);

        for (Facture facture : factures) {
            FactureDisponibilite dispo = new FactureDisponibilite();
            dispo.setFactureId(facture.getId());
            dispo.setType(facture.getTypeFacture());
            dispo.setMontant(facture.getMontant());

            // Quotas pour retraités et actifs
            dispo.setQuotaRetraites(facture.getNbBenifRetraite());
            dispo.setQuotaActifs(facture.getNbBenifActif());

            // Compter les attributions déjà faites
            List<DossierEstivageEte> dossiersAttribues = dossierRepository.findByAnneeAndFactureId(annee, facture.getId());

            long retraitesAttribues = dossiersAttribues.stream()
                    .filter(dossierEstivageEte -> estRetraite(dossierEstivageEte.getMatricule()))
                    .count();

            long actifsAttribues = dossiersAttribues.stream()
                    .filter(d -> !estRetraite(d.getMatricule()))
                    .count();

            dispo.setRetraitesAttribues((int) retraitesAttribues);
            dispo.setActifsAttribues((int) actifsAttribues);
            disponibilites.put(facture.getId(), dispo);
        }

        return disponibilites;
    }

    /**
     * Vérifie si un adhérent est retraité
     */
    private boolean estRetraite(Integer matricule) {
        Adherent adherent = adherentService.getAdherentByNumPpr(matricule);
        return (adherent.getPosition().getType().equalsIgnoreCase("ret") || adherent.getPosition().getType().equalsIgnoreCase("dcd"))
                && adherent.getPosition().isDroit();

    }

    /**
     * Nouvelle méthode qui traite tous les dossiers avec tous leurs choix
     */
    private void classifierTousDossiers(
            List<DossierEstivageEte> dossiers,
            Map<Long, CentreDisponibilite> disponibilitesCentres,
            Map<Long, FactureDisponibilite> disponibilitesFactures,
            ClassificationResult result,
            boolean appliquerChangements) {

        System.out.println("\n--- Traitement de tous les dossiers (" + dossiers.size() + ") ---");

        // Trier par score décroissant
        List<DossierEstivageEte> dossiersTries = dossiers.stream()
                .sorted((d1, d2) -> Double.compare(d2.getScore(), d1.getScore()))
                .toList();

        // Séparer retraités et actifs pour les logs et validation
        List<DossierEstivageEte> retraites = dossiersTries.stream()
                .filter(dossierEstivageEte -> estRetraite(dossierEstivageEte.getMatricule()))
                .toList();

        List<DossierEstivageEte> actifs = dossiersTries.stream()
                .filter(d -> !estRetraite(d.getMatricule()))
                .toList();

        System.out.println("Retraités: " + retraites.size() + ", Actifs: " + actifs.size());


        // Fusionner et trier tous les éligibles
        List<DossierEstivageEte> tousEligibles = new ArrayList<>();
        tousEligibles.addAll(retraites);
        tousEligibles.addAll(actifs);
        tousEligibles.sort((d1, d2) -> Double.compare(d2.getScore(), d1.getScore()));

        // Traiter chaque dossier
        for (DossierEstivageEte dossier : tousEligibles) {
            boolean attribue = false;

            // IMPORTANT: Prendre TOUS les choix, sans filtre
            List<ChoixEstivageEte> choixTries = dossier.getChoix().stream()
                    .sorted(Comparator.comparing(ChoixEstivageEte::getNumeroPriorite))
                    .toList();

            System.out.println("\nTraitement de " + dossier.getNumeroDossier() +
                    " (Score: " + dossier.getScore() + ")");

            // Essayer chaque choix dans l'ordre
            for (ChoixEstivageEte choix : choixTries) {
                if (choix.getCentre() != null) {
                    // Traitement CENTRE
                    attribue = traiterChoixCentre(dossier, choix, disponibilitesCentres,
                            result, appliquerChangements);
                    if (attribue) break;
                } else if (choix.getFacture() != null) {
                    // Traitement FACTURE
                    attribue = traiterChoixFacture(dossier, choix, disponibilitesFactures,
                            result, appliquerChangements);
                    if (attribue) break;
                }
            }

            if (!attribue) {
                System.out.println("- Liste d'attente: " + dossier.getNumeroDossier() +
                        " (aucun choix disponible)");
                result.ajouterDossierAttente(dossier);
                if (appliquerChangements) {
                    dossier.setDernierStatut("REJETE_APRES_SELECTION");
                    dossier.setMotif("Score insuffisant");
                    DossierEstivageEte savedDossier = dossierRepository.save(dossier);
                    addToHistorique(savedDossier);
                }
            }
        }
    }

    private void addToHistorique(DossierEstivageEte dossier) {
        HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
        historique.setDossier(dossier);
        historique.setNumeroDossier(dossier.getNumeroDossier());
        historique.setDateModif(new Date());
        historique.setStatut(dossier.getDernierStatut());
        historique.setDetail(dossier.getMotif());
        historique.setAuteur("Système");
        historiqueDossierEstivageRepository.save(historique);
    }

    /**
     * Traite un choix de type CENTRE
     */
    private boolean traiterChoixCentre(
            DossierEstivageEte dossier,
            ChoixEstivageEte choix,
            Map<Long, CentreDisponibilite> disponibilites,
            ClassificationResult result,
            boolean appliquerChangements) {

        CentreEstivage centre = choix.getCentre();
        CentreDisponibilite dispo = disponibilites.get(centre.getId());
        if (dispo == null) return false;

        boolean estRet = estRetraite(dossier.getMatricule());
        int restants = estRet
                ? dispo.getQuotaRetraites() - dispo.getRetraitesAttribues()
                : dispo.getQuotaActifs() - dispo.getActifsAttribues();

        if (restants > 0) {
            if (appliquerChangements) {
                choix.setStatut("ATTRIBUE");
                dossier.setDernierStatut("SELECTIONNE");
                dossier.setMotif("Choix attribué");

                DossierEstivageEte saved = dossierRepository.save(dossier);
                addToHistorique(saved);  // réutiliser votre méthode existante

                // Mettre à jour le compteur de la bonne catégorie
                if (estRet) dispo.setRetraitesAttribues(dispo.getRetraitesAttribues() + 1);
                else        dispo.setActifsAttribues(dispo.getActifsAttribues() + 1);

                choixRepository.save(choix);
            }
            result.ajouterDossierSelectionne(dossier, centre.getNom());
            return true;
        }

        System.out.println("  -> Centre " + centre.getNom() + " indisponible " +
                "(restants " + (estRet ? "retraités" : "actifs") + ": " + restants + ")");
        return false;
    }

    /**
     * Traite un choix de type FACTURE
     */
    private boolean traiterChoixFacture(
            DossierEstivageEte dossier,
            ChoixEstivageEte choix,
            Map<Long, FactureDisponibilite> disponibilites,
            ClassificationResult result,
            boolean appliquerChangements) {

        Facture facture = choix.getFacture();
        FactureDisponibilite dispo = disponibilites.get(facture.getId());

        if (dispo == null) return false;

        int placesRestantes = estRetraite(dossier.getMatricule()) ?
                dispo.getRetraitesRestants() : dispo.getActifsRestants();
        System.out.println("  Facture " + facture.getTypeFacture() +
                " - places restantes: " + placesRestantes +
                " (retraités: " + dispo.getRetraitesRestants() +
                ", actifs: " + dispo.getActifsRestants() + ")");

        if (placesRestantes > 0) {
            System.out.println("  - Choix #" + choix.getNumeroPriorite() +
                    " - Facture " + facture.getTypeFacture() + " disponible");

            if (appliquerChangements) {
                choix.setStatut("ATTRIBUE");
                dossier.setDernierStatut("SELECTIONNE");
                DossierEstivageEte savedDossier = dossierRepository.save(dossier);
                HistoriqueDossierEstivageEte historique = new HistoriqueDossierEstivageEte();
                historique.setDossier(savedDossier);
                historique.setNumeroDossier(savedDossier.getNumeroDossier());
                historique.setDateModif(new Date());
                historique.setStatut(savedDossier.getDernierStatut());
                historique.setDetail("Choix attribué");
                historiqueDossierEstivageRepository.save(historique);
                // Mettre à jour les disponibilités
                if (estRetraite(dossier.getMatricule())) {
                    dispo.setRetraitesAttribues(dispo.getRetraitesAttribues() + 1);
                } else {
                    dispo.setActifsAttribues(dispo.getActifsAttribues() + 1);
                }

                choix.setStatut("ATTRIBUE");
                choixRepository.save(choix);
            }

            result.ajouterDossierSelectionne(dossier, "Remboursement " + facture.getTypeFacture());
            return true;
        }

        System.out.println("  -> Choix #" + choix.getNumeroPriorite() +
                " - Facture " + facture.getTypeFacture() + " indisponible");
        return false;
    }

    /**
     * Marque les dossiers non sélectionnés
     */
    private void marquerDossiersNonSelectionnes(ClassificationResult result, boolean appliquerChangements) {
        System.out.println("\n--- Traitement des dossiers non sélectionnés ---");
        // Construire un Set des IDs déjà traités (lookup O(1))
        Set<Long> idsTraites = new HashSet<>();
        result.getDossiersSelectionnesList().stream().map(DossierResult::getDossierId).forEach(idsTraites::add);
        result.getDossiersAttenteList().stream()   .map(DossierResult::getDossierId).forEach(idsTraites::add);
        result.getDossiersRejetesList().stream()   .map(DossierResult::getDossierId).forEach(idsTraites::add);

        // Récupérer SEULEMENT par statut — pas de NOT IN → pas d'explosion de paramètres
        List<String> statutsActifs = Arrays.asList("ENVOYE", "EN_ATTENTE", "CHOIX_ENREGISTRES", "EN_COURS");
        List<DossierEstivageEte> tousEnAttente = dossierRepository
                .findByAnneeAndDernierStatutIn(result.getAnnee(), statutsActifs);

        // Filtrer en mémoire Java pour exclure les déjà traités
        List<DossierEstivageEte> dossiersRestants = tousEnAttente.stream()
                .filter(d -> !idsTraites.contains(d.getId()))
                .toList();

        for (DossierEstivageEte dossier : dossiersRestants) {
            result.ajouterDossierRejete(dossier, "Score insuffisant");
            if (appliquerChangements) {
                dossier.setDernierStatut("REJETE_APRES_SELECTION");
                dossier.setMotif("Score insuffisant");
                addToHistorique(dossierRepository.save(dossier));
            }
        }

        // Pour les dossiers ignorés, même approche
        List<String> tousStatuts = Arrays.asList(
                "ENVOYE", "EN_ATTENTE", "CHOIX_ENREGISTRES", "EN_COURS",
                "SELECTIONNE", "REJETE_APRES_SELECTION"
        );
        List<DossierEstivageEte> dossiersIgnores = dossierRepository
                .findByAnneeAndDernierStatutNotIn(result.getAnnee(), statutsActifs)
                .stream()
                .filter(d -> !idsTraites.contains(d.getId()))
                .toList();
//        // Récupérer tous les dossiers non traités
//        List<Long> idsTraites = new ArrayList<>();
//        idsTraites.addAll(result.getDossiersSelectionnesList().stream()
//                .map(DossierResult::getDossierId).toList());
//        idsTraites.addAll(result.getDossiersAttenteList().stream()
//                .map(DossierResult::getDossierId).toList());
//        idsTraites.addAll(result.getDossiersRejetesList().stream()
//                .map(DossierResult::getDossierId).toList());
//
//        // Récupérer les dossiers restants qui sont ENVOYÉS ou EN_ATTENTE
//        List<DossierEstivageEte> dossiersRestants = dossierRepository.findByAnneeAndIdNotInAndDernierStatutIn(
//                result.getAnnee(),
//                idsTraites,
//                Arrays.asList("ENVOYE", "EN_ATTENTE", "CHOIX_ENREGISTRES", "EN_COURS")
//        );
//
//        for (DossierEstivageEte dossier : dossiersRestants) {
//            System.out.println("-> Dossier non sélectionné: " + dossier.getNumeroDossier() +
//                    " (Statut actuel: " + dossier.getDernierStatut() + ")");
//            result.ajouterDossierRejete(dossier, "Score insuffisant");
//
//            if (appliquerChangements) {
//                dossier.setDernierStatut("REJETE_APRES_SELECTION");
//                dossier.setMotif("Score insuffisant");
//                DossierEstivageEte savedDossier = dossierRepository.save(dossier);
//                addToHistorique(savedDossier);
//            }
//        }
//
//        // Log des dossiers ignorés (déjà rejetés avec d'autres motifs)
//        List<DossierEstivageEte> dossiersIgnores = dossierRepository.findByAnneeAndIdNotInAndDernierStatutNotIn(
//                result.getAnnee(),
//                idsTraites,
//                Arrays.asList("ENVOYE", "EN_ATTENTE", "CHOIX_ENREGISTRES", "EN_COURS")
//        );

        if (!dossiersIgnores.isEmpty()) {
            System.out.println("\n--- Dossiers ignorés (déjà traités avec d'autres statuts) ---");
            for (DossierEstivageEte dossier : dossiersIgnores) {
                System.out.println("ℹ️ Dossier ignoré: " + dossier.getNumeroDossier() +
                        " (Statut: " + dossier.getDernierStatut() +
                        ", Motif: " + dossier.getMotif() + ")");
            }
        }
    }
}

