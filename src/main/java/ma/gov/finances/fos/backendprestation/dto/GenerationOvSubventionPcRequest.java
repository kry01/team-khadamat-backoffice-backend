package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

import java.util.List;

/** Demande de generation d'un ordre de virement pour la subvention PC/Tablette. */
@Data
public class GenerationOvSubventionPcRequest {

    /** Demandes a virer. Elles doivent toutes etre au statut VISE. */
    private List<Long> idsDemandes;

    /** Exercice concerne. */
    private Integer annee;

    /** Gestionnaire DAF a l'origine de l'action. */
    private String utilisateur;
}