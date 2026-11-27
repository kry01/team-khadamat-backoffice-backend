package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.model.HistoriqueDemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.model.StatutSubventionPc;
import ma.gov.finances.fos.backendprestation.repository.DemandeSubventionPcRepository;
import ma.gov.finances.fos.backendprestation.repository.HistoriqueDemandeSubventionPcRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class SubventionPcBackOfficeServiceImpl implements SubventionPcBackOfficeService {

    private final DemandeSubventionPcRepository demandeRepository;
    private final HistoriqueDemandeSubventionPcRepository historiqueRepository;

    /** Dossier racine des fichiers (fichier.upload.directory=C:/upload/). */
    @Value("${fichier.upload.directory}")
    private String uploadDir;

    /** Sous-dossier des fiches incident / justificatifs de paiement. */
    private static final String DOSSIER_JUSTIF_SPC = "justificatifs-paiement-spc";

    /** Taille maximale d'une fiche incident : 5 Mo. */
    private static final long TAILLE_MAX_JUSTIF = 5L * 1024 * 1024;

    /** Types acceptés et extension enregistrée sur le disque. */
    private static final Map<String, String> EXTENSIONS_JUSTIF = Map.of(
            "application/pdf", ".pdf",
            "image/jpeg", ".jpg",
            "image/png", ".png");

    public SubventionPcBackOfficeServiceImpl(DemandeSubventionPcRepository demandeRepository,
                                             HistoriqueDemandeSubventionPcRepository historiqueRepository) {
        this.demandeRepository = demandeRepository;
        this.historiqueRepository = historiqueRepository;
    }

    /* ------------------------------------------------------------------ */
    /* Consultation                                                        */
    /* ------------------------------------------------------------------ */

    @Override
    public List<DemandeSubventionPc> getAllDemandes() {
        return demandeRepository.findAll().stream()
                .sorted(Comparator.comparing(DemandeSubventionPc::getDateCreation,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public DemandeSubventionPc getDemandeById(Long id) throws ElementNotFoundException {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new ElementNotFoundException("Demande introuvable : " + id));
    }

    @Override
    public List<DemandeSubventionPc> rechercher(Integer annee, String statut,
                                                Integer matricule, String recherche) {
        return getAllDemandes().stream()
                .filter(d -> annee == null || d.getAnnee() == annee)
                .filter(d -> estVide(statut) || statut.equals(d.getDernierStatut()))
                .filter(d -> matricule == null || matricule.equals(d.getMatricule()))
                .filter(d -> estVide(recherche) || correspond(d, recherche))
                .toList();
    }

    /** Recherche libre sur le numero de dossier, l'adherent, l'enfant et le code Massar. */
    private boolean correspond(DemandeSubventionPc d, String recherche) {
        String cible = String.join(" ",
                        nz(d.getNumeroDossier()), nz(d.getNomAdherent()), nz(d.getPrenomAdherent()),
                        nz(d.getNomEnfant()), nz(d.getPrenomEnfant()), nz(d.getCodeMassar()),
                        d.getMatricule() == null ? "" : d.getMatricule().toString())
                .toLowerCase(Locale.ROOT);
        return cible.contains(recherche.toLowerCase(Locale.ROOT));
    }

    @Override
    public List<HistoriqueDemandeSubventionPc> getHistorique(Long demandeId) {
        return historiqueRepository.findByDemandeIdOrderByDateActionDesc(demandeId);
    }

    @Override
    public Map<String, Long> compterParStatut(Integer annee) {
        Map<String, Long> compteurs = new LinkedHashMap<>();
        List<DemandeSubventionPc> demandes = annee == null
                ? demandeRepository.findAll()
                : demandeRepository.findByAnnee(annee);

        for (String statut : List.of(
                StatutSubventionPc.ENVOYE, StatutSubventionPc.RESCAN,
                StatutSubventionPc.REJETE_NOUVEAU_SCAN, StatutSubventionPc.SELECTIONNE,
                StatutSubventionPc.VALIDE, StatutSubventionPc.ENVOI_DAF,
                StatutSubventionPc.RETOUR_DAF, StatutSubventionPc.VISE,
                StatutSubventionPc.VIRE, StatutSubventionPc.REJETE_METIER)) {

            long n = demandes.stream()
                    .filter(d -> statut.equals(d.getDernierStatut()))
                    .count();
            compteurs.put(statut, n);
        }
        compteurs.put("TOTAL", (long) demandes.size());
        return compteurs;
    }

    /* ------------------------------------------------------------------ */
    /* Transitions de statut (annexe 2)                                    */
    /* ------------------------------------------------------------------ */

    @Override
    @Transactional
    public int accepter(List<Long> ids, String utilisateur) throws CantProceedException {
        return transitionner(ids,
                Set.of(StatutSubventionPc.ENVOYE, StatutSubventionPc.RESCAN,
                        StatutSubventionPc.RETOUR_DAF),
                StatutSubventionPc.SELECTIONNE, null, utilisateur);
    }

    @Override
    @Transactional
    public int valider(List<Long> ids, String utilisateur) throws CantProceedException {
        return transitionner(ids,
                Set.of(StatutSubventionPc.SELECTIONNE),
                StatutSubventionPc.VALIDE, null, utilisateur);
    }

    @Override
    @Transactional
    public int rejeter(List<Long> ids, String motif, String utilisateur) throws CantProceedException {
        exigerMotif(motif);
        return transitionner(ids,
                Set.of(StatutSubventionPc.ENVOYE, StatutSubventionPc.RESCAN,
                        StatutSubventionPc.SELECTIONNE, StatutSubventionPc.RETOUR_DAF),
                StatutSubventionPc.REJETE_METIER, motif, utilisateur);
    }

    @Override
    @Transactional
    public int rejeterPourRescan(List<Long> ids, String motif, String utilisateur) throws CantProceedException {
        exigerMotif(motif);
        return transitionner(ids,
                Set.of(StatutSubventionPc.ENVOYE, StatutSubventionPc.RESCAN),
                StatutSubventionPc.REJETE_NOUVEAU_SCAN, motif, utilisateur);
    }

    @Override
    @Transactional
    public int envoyerDaf(List<Long> ids, String utilisateur) throws CantProceedException {
        return transitionner(ids,
                Set.of(StatutSubventionPc.VALIDE),
                StatutSubventionPc.ENVOI_DAF, null, utilisateur);
    }

    @Override
    @Transactional
    public int retourDaf(List<Long> ids, String motif, String utilisateur) throws CantProceedException {
        exigerMotif(motif);
        return transitionner(ids,
                Set.of(StatutSubventionPc.ENVOI_DAF),
                StatutSubventionPc.RETOUR_DAF, motif, utilisateur);
    }

    @Override
    @Transactional
    public int viser(List<Long> ids, String utilisateur) throws CantProceedException {
        return transitionner(ids,
                Set.of(StatutSubventionPc.ENVOI_DAF),
                StatutSubventionPc.VISE, null, utilisateur);
    }

    @Override
    @Transactional
    public int genererOv(List<Long> ids, String refOv, String utilisateur) throws CantProceedException {
        if (ids == null || ids.isEmpty()) {
            throw new CantProceedException("Aucune demande selectionnee.");
        }
        // TODO produire les fichiers OV et UNL via OrdreVirementUnlService, comme pour l'estivage.
        String reference = estVide(refOv) ? "OV-SPC-" + System.currentTimeMillis() : refOv;

        int traitees = 0;
        for (Long id : ids) {
            DemandeSubventionPc demande = charger(id);
            if (!StatutSubventionPc.VISE.equals(demande.getDernierStatut())) {
                continue;
            }
            demande.setDernierStatut(StatutSubventionPc.VIRE);
            demande.setRefOv(reference);
            demande.setMontantVire(demande.getMontant());
            demandeRepository.save(demande);
            tracer(demande, StatutSubventionPc.VIRE, "OV " + reference, utilisateur);
            traitees++;
        }
        if (traitees == 0) {
            throw new CantProceedException("Aucune demande visee dans la selection.");
        }
        return traitees;
    }

    /* ------------------------------------------------------------------ */
    /* Fiche incident / justificatif de paiement                           */
    /* ------------------------------------------------------------------ */

    /**
     * Enregistre la fiche incident (ou le justificatif de paiement) d'une demande.
     * Le statut de la demande ne change pas ; l'ajout est trace dans l'historique.
     * Fichier stocke dans {fichier.upload.directory}/justificatifs-paiement-spc/.
     */
    @Override
    @Transactional
    public void uploadJustifPaiement(Long id, MultipartFile file, String utilisateur) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fichier est obligatoire.");
        }
        if (file.getSize() > TAILLE_MAX_JUSTIF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fichier dépasse 5 Mo.");
        }
        String extension = EXTENSIONS_JUSTIF.get(file.getContentType());
        if (extension == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Seuls les fichiers PDF, JPG et PNG sont acceptés.");
        }

        DemandeSubventionPc demande = demandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Demande introuvable : " + id));

        try {
            Path dossier = Paths.get(uploadDir, DOSSIER_JUSTIF_SPC).toAbsolutePath().normalize();
            Files.createDirectories(dossier);

            // Nom généré côté serveur : jamais le nom d'origine du fichier
            String numero = nz(demande.getNumeroDossier()).replaceAll("[^A-Za-z0-9_-]", "_");
            String nomFichier = "justif_paiement_spc_" + numero + "_" + UUID.randomUUID() + extension;

            Files.copy(file.getInputStream(), dossier.resolve(nomFichier), StandardCopyOption.REPLACE_EXISTING);

            demande.setJustifPaiement(nomFichier);
            demandeRepository.save(demande);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erreur lors de l'enregistrement du fichier.", e);
        }

        tracer(demande, demande.getDernierStatut(),
                "Fiche incident / justificatif de paiement ajouté", utilisateur);
    }

    /* ------------------------------------------------------------------ */
    /* Mecanique commune                                                   */
    /* ------------------------------------------------------------------ */

    /**
     * Applique une transition aux demandes dont le statut courant l'autorise.
     * Les demandes hors etat sont ignorees, ce qui rend l'action groupee sure.
     */
    private int transitionner(List<Long> ids, Set<String> statutsAutorises,
                              String nouveauStatut, String motif, String utilisateur)
            throws CantProceedException {

        if (ids == null || ids.isEmpty()) {
            throw new CantProceedException("Aucune demande selectionnee.");
        }

        int traitees = 0;
        for (Long id : ids) {
            DemandeSubventionPc demande = charger(id);
            if (!statutsAutorises.contains(demande.getDernierStatut())) {
                continue;
            }
            demande.setDernierStatut(nouveauStatut);
            if (motif != null) {
                demande.setMotif(motif);
            }
            if (StatutSubventionPc.VALIDE.equals(nouveauStatut)) {
                demande.setDateValidation(new Date());
            }
            demandeRepository.save(demande);
            tracer(demande, nouveauStatut, motif, utilisateur);
            traitees++;
        }

        if (traitees == 0) {
            throw new CantProceedException(
                    "Aucune demande de la selection n'est dans un etat permettant cette action.");
        }
        return traitees;
    }

    private DemandeSubventionPc charger(Long id) throws CantProceedException {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new CantProceedException("Demande introuvable : " + id));
    }

    private void tracer(DemandeSubventionPc demande, String statut, String motif, String utilisateur) {
        HistoriqueDemandeSubventionPc h = new HistoriqueDemandeSubventionPc();
        h.setDemande(demande);
        h.setStatut(statut);
        h.setMotif(motif);
        h.setUtilisateur(estVide(utilisateur) ? "METIER" : utilisateur);
        historiqueRepository.save(h);
    }

    private void exigerMotif(String motif) throws CantProceedException {
        if (estVide(motif)) {
            throw new CantProceedException("Le motif est obligatoire pour cette action.");
        }
    }

    private boolean estVide(String v) {
        return v == null || v.isBlank();
    }

    private String nz(String v) {
        return v == null ? "" : v;
    }
}