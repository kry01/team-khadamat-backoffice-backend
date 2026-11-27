package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

import java.util.List;

/** Corps des actions groupees du back-office. */
@Data
public class ActionSubventionPcRequest {

    /** Demandes concernees. */
    private List<Long> ids;

    /** Motif, obligatoire pour un rejet ou un retour DAF. */
    private String motif;

    /** Gestionnaire a l'origine de l'action, trace dans l'historique. */
    private String utilisateur;

    /** Reference de l'OV, pour la generation de l'ordre de virement. */
    private String refOv;
}