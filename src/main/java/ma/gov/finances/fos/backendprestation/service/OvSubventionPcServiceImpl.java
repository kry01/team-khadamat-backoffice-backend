package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.dto.BeneficiaireSubventionPcDTO;
import ma.gov.finances.fos.backendprestation.dto.GenerationOvSubventionPcRequest;
import ma.gov.finances.fos.backendprestation.dto.ResultatOvSubventionPcDTO;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.*;
import ma.gov.finances.fos.backendprestation.repository.CompteurOVRepository;
import ma.gov.finances.fos.backendprestation.repository.DemandeSubventionPcRepository;
import ma.gov.finances.fos.backendprestation.repository.HistoriqueDemandeSubventionPcRepository;
import ma.gov.finances.fos.backendprestation.repository.OrdreVirementUnlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OvSubventionPcServiceImpl implements OvSubventionPcService {

    private static final String PRESTATION = "SUBVENTION_PC";
    private static final String TYPE_COMPTEUR = "OV";
    /** Compteur UNL propre a la subvention PC, independant de l'estivage. */
    private static final String TYPE_COMPTEUR_UNL = "UNL_SPC";

    private final DemandeSubventionPcRepository demandeRepository;
    private final HistoriqueDemandeSubventionPcRepository historiqueRepository;
    private final OrdreVirementUnlRepository ovRepository;
    private final CompteurOVRepository compteurRepository;

    /** Dossier de stockage des PDF et UNL (C:/upload). */
    @Value("${file.upload-dir}")
    private String uploadDir;

    public OvSubventionPcServiceImpl(DemandeSubventionPcRepository demandeRepository,
                                     HistoriqueDemandeSubventionPcRepository historiqueRepository,
                                     OrdreVirementUnlRepository ovRepository,
                                     CompteurOVRepository compteurRepository) {
        this.demandeRepository = demandeRepository;
        this.historiqueRepository = historiqueRepository;
        this.ovRepository = ovRepository;
        this.compteurRepository = compteurRepository;
    }

    @Override
    @Transactional
    public ResultatOvSubventionPcDTO genererOv(GenerationOvSubventionPcRequest requete)
            throws CantProceedException {

        if (requete.getIdsDemandes() == null || requete.getIdsDemandes().isEmpty()) {
            throw new CantProceedException("Aucune demande selectionnee.");
        }

        // 1. Ne retenir que les demandes reellement visees.
        List<DemandeSubventionPc> demandes = new ArrayList<>();
        for (Long id : requete.getIdsDemandes()) {
            DemandeSubventionPc d = demandeRepository.findById(id)
                    .orElseThrow(() -> new CantProceedException("Demande introuvable : " + id));

            if (!StatutSubventionPc.VISE.equals(d.getDernierStatut())) {
                throw new CantProceedException(
                        "La demande " + d.getNumeroDossier() + " n'est pas visee par la DAF.");
            }
            if (d.getRib() == null || d.getRib().isBlank()) {
                throw new CantProceedException(
                        "Aucun RIB sur la demande " + d.getNumeroDossier() + ".");
            }
            demandes.add(d);
        }

        boolean enMasse = demandes.size() >= SEUIL_OV_MASSE;
        int annee = requete.getAnnee() != null ? requete.getAnnee() : LocalDate.now().getYear();

        // 2. Numerotation de l'OV, et numero UNL propre a la subvention pour un OV de masse.
        int numero = prochainNumero(TYPE_COMPTEUR);
        String ref = String.format("OV/%s/%d/%03d", "SPC", annee, numero);

        double montantTotal = demandes.stream()
                .mapToDouble(d -> d.getMontant() == null ? 0d : d.getMontant())
                .sum();

        // 3. Creation de l'ordre de virement.
        OrdreVirementUnl ov = new OrdreVirementUnl();
        ov.set_id(UUID.randomUUID());
        ov.setRef(ref);
        ov.setPrestation(PRESTATION);
        ov.setDateGenerationOv(LocalDate.now());
        ov.setNombreDossiers(demandes.size());
        ov.setMontantTotal(montantTotal);
        ov.setTypeOV(enMasse ? "en masse" : "individuel");
        ov.setTypeRemboursement("DON");
        ov.setNumeroUNL(enMasse ? prochainNumero(TYPE_COMPTEUR_UNL) : null);
        ov.setEstExtourne(false);
        ov = ovRepository.save(ov);

        // 4. Passage au statut VIRE.
        List<BeneficiaireSubventionPcDTO> beneficiaires = new ArrayList<>();
        for (DemandeSubventionPc d : demandes) {
            d.setDernierStatut(StatutSubventionPc.VIRE);
            d.setRefOv(ref);
            d.setMontantVire(d.getMontant());
            d.setDateValidation(new Date());
            demandeRepository.save(d);

            tracer(d, StatutSubventionPc.VIRE, "OV " + ref, requete.getUtilisateur());

            String nomComplet = ((d.getNomAdherent() == null ? "" : d.getNomAdherent()) + " "
                    + (d.getPrenomAdherent() == null ? "" : d.getPrenomAdherent())).trim();

            beneficiaires.add(new BeneficiaireSubventionPcDTO(
                    String.valueOf(d.getMatricule()),
                    nomComplet,
                    d.getRib(),
                    d.getMontant() == null ? 0d : d.getMontant(),
                    "",
                    String.valueOf(d.getMatricule())));
        }

        ResultatOvSubventionPcDTO resultat = new ResultatOvSubventionPcDTO();
        resultat.setOv(ov);
        resultat.setBeneficiaires(beneficiaires);
        resultat.setDemandesVirees(demandes.size());
        resultat.setUnlRequis(enMasse);
        return resultat;
    }

    /** Incremente le compteur du type donne ("OV" ou "UNL_SPC"), en le creant au premier usage. */
    private int prochainNumero(String type) {
        CompteurOV compteur = compteurRepository.findCompteurOVByType(type);
        if (compteur == null) {
            compteur = new CompteurOV();
            compteur.setType(type);
            compteur.setDernierNumero(0);
        }
        int numero = (compteur.getDernierNumero() == null ? 0 : compteur.getDernierNumero()) + 1;
        compteur.setDernierNumero(numero);
        compteur.setDateMiseAJour(LocalDate.now());
        compteurRepository.save(compteur);
        return numero;
    }

    // ------------------------------------------------------------------
    // Fichiers OV / UNL
    // ------------------------------------------------------------------

    @Override
    @Transactional
    public OrdreVirementUnl enregistrerFichiers(UUID ovId, MultipartFile fichierOV, MultipartFile fichierUNL)
            throws CantProceedException {

        OrdreVirementUnl ov = trouverOv(ovId);

        if (fichierOV != null && !fichierOV.isEmpty()) {
            Path chemin = ecrireSurDisque(fichierOV);
            ov.setFichierOV(chemin.getFileName().toString());
            ov.setPathFichierOV(chemin.toString());
        }
        if (fichierUNL != null && !fichierUNL.isEmpty()) {
            Path chemin = ecrireSurDisque(fichierUNL);
            ov.setFichierUNL(chemin.getFileName().toString());
            ov.setPathFichierUNL(chemin.toString());
        }
        return ovRepository.save(ov);
    }

    @Override
    public Resource chargerFichier(UUID ovId, String type) throws CantProceedException {
        OrdreVirementUnl ov = trouverOv(ovId);

        String chemin = "unl".equalsIgnoreCase(type) ? ov.getPathFichierUNL() : ov.getPathFichierOV();
        if (chemin == null || chemin.isBlank() || !Files.exists(Paths.get(chemin))) {
            throw new CantProceedException("Le fichier " + type.toUpperCase()
                    + " de l'OV " + ov.getRef() + " est introuvable.");
        }
        try {
            return new UrlResource(Paths.get(chemin).toUri());
        } catch (MalformedURLException e) {
            throw new CantProceedException("Chemin de fichier invalide : " + chemin);
        }
    }

    private OrdreVirementUnl trouverOv(UUID ovId) throws CantProceedException {
        OrdreVirementUnl ov = ovRepository.findById(ovId)
                .orElseThrow(() -> new CantProceedException("Ordre de virement introuvable."));
        if (!PRESTATION.equals(ov.getPrestation())) {
            throw new CantProceedException("Cet ordre de virement n'appartient pas a la subvention PC.");
        }
        return ov;
    }

    private Path ecrireSurDisque(MultipartFile fichier) throws CantProceedException {
        String nomOriginal = fichier.getOriginalFilename();
        if (nomOriginal == null || nomOriginal.isBlank()) {
            throw new CantProceedException("Nom de fichier manquant.");
        }

        String nom = Paths.get(nomOriginal).getFileName().toString();

        Path dossier = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path cible = dossier.resolve(nom).normalize();
        if (!cible.startsWith(dossier)) {
            throw new CantProceedException("Nom de fichier invalide : " + nomOriginal);
        }
        if (Files.exists(cible)) {
            throw new CantProceedException("Un fichier " + nom + " existe deja dans " + dossier
                    + ". Il n'a pas ete remplace.");
        }
        try (InputStream in = fichier.getInputStream()) {
            Files.createDirectories(dossier);
            Files.copy(in, cible);
            return cible;
        } catch (IOException e) {
            throw new CantProceedException("Impossible d'ecrire " + nom + " : " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    @Override
    public List<OrdreVirementUnl> anciensOrdres(Integer annee) {
        return ovRepository.findAll().stream()
                .filter(o -> PRESTATION.equals(o.getPrestation()))
                .filter(o -> annee == null
                        || (o.getDateGenerationOv() != null
                        && o.getDateGenerationOv().getYear() == annee))
                .sorted((a, b) -> {
                    if (a.getDateGenerationOv() == null || b.getDateGenerationOv() == null) return 0;
                    return b.getDateGenerationOv().compareTo(a.getDateGenerationOv());
                })
                .toList();
    }

    private void tracer(DemandeSubventionPc demande, String statut, String motif, String utilisateur) {
        HistoriqueDemandeSubventionPc h = new HistoriqueDemandeSubventionPc();
        h.setDemande(demande);
        h.setStatut(statut);
        h.setMotif(motif);
        h.setUtilisateur(utilisateur == null || utilisateur.isBlank() ? "DAF" : utilisateur);
        historiqueRepository.save(h);
    }
}