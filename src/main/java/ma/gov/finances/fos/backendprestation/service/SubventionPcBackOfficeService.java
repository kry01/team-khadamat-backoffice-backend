package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.model.HistoriqueDemandeSubventionPc;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/** Traitement metier des demandes (annexe 2 : workflow back-office). */
public interface SubventionPcBackOfficeService {

    List<DemandeSubventionPc> getAllDemandes();

    DemandeSubventionPc getDemandeById(Long id) throws ElementNotFoundException;

    /** Recherche multicriteres, les criteres nuls etant ignores. */
    List<DemandeSubventionPc> rechercher(Integer annee, String statut, Integer matricule,
                                         String recherche);

    List<HistoriqueDemandeSubventionPc> getHistorique(Long demandeId);

    /** Nombre de demandes par statut pour l'exercice. */
    Map<String, Long> compterParStatut(Integer annee);

    /** Acceptation par le metier : ENVOYE, RESCAN ou RETOUR_DAF vers SELECTIONNE. */
    int accepter(List<Long> ids, String utilisateur) throws CantProceedException;

    /** Validation par le metier : SELECTIONNE vers VALIDE. */
    int valider(List<Long> ids, String utilisateur) throws CantProceedException;

    /** Rejet definitif avec motif. */
    int rejeter(List<Long> ids, String motif, String utilisateur) throws CantProceedException;

    /** Probleme de scan : l'adherent pourra redeposer ses documents. */
    int rejeterPourRescan(List<Long> ids, String motif, String utilisateur) throws CantProceedException;

    /** Envoi a la DAF : VALIDE vers ENVOI_DAF. */
    int envoyerDaf(List<Long> ids, String utilisateur) throws CantProceedException;

    /** Retour de la DAF vers le metier. */
    int retourDaf(List<Long> ids, String motif, String utilisateur) throws CantProceedException;

    /** Validation par la DAF : ENVOI_DAF vers VISE. */
    int viser(List<Long> ids, String utilisateur) throws CantProceedException;

    /** Generation de l'ordre de virement : VISE vers VIRE. */
    int genererOv(List<Long> ids, String refOv, String utilisateur) throws CantProceedException;
    void uploadJustifPaiement(Long id, MultipartFile file, String utilisateur);}