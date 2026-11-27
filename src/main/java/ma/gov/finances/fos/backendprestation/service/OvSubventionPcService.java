package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.dto.GenerationOvSubventionPcRequest;
import ma.gov.finances.fos.backendprestation.dto.ResultatOvSubventionPcDTO;
import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/** Ordres de virement de la prestation Subvention PC/Tablette. */
public interface OvSubventionPcService {

    /** Seuil a partir duquel un fichier UNL accompagne le PDF. */
    int SEUIL_OV_MASSE = 11;

    /**
     * Genere l'ordre de virement des demandes visees et les passe au statut VIRE.
     * En dessous de {@link #SEUIL_OV_MASSE} dossiers, l'OV est individuel et seul
     * un PDF est attendu ; au-dela, il est de masse et un UNL s'y ajoute.
     */
    ResultatOvSubventionPcDTO genererOv(GenerationOvSubventionPcRequest requete)
            throws CantProceedException;

    /** Ecrit le PDF (et le UNL s'il y en a un) dans le dossier d'upload et enregistre leurs chemins. */
    OrdreVirementUnl enregistrerFichiers(UUID ovId, MultipartFile fichierOV, MultipartFile fichierUNL)
            throws CantProceedException;

    /** Renvoie le fichier OV ("ov") ou UNL ("unl") d'un ordre de virement. */
    Resource chargerFichier(UUID ovId, String type) throws CantProceedException;

    /** Ordres de virement deja generes pour l'exercice. */
    List<OrdreVirementUnl> anciensOrdres(Integer annee);
}