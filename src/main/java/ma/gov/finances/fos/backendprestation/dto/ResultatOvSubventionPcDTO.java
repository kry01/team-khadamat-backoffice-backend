package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;
import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;

import java.util.List;

/**
 * Reponse de la generation : l'ordre de virement et ses beneficiaires.
 * Le front produit le PDF a partir de ces donnees, et le fichier UNL
 * en plus lorsque l'OV est de masse.
 */
@Data
public class ResultatOvSubventionPcDTO {

    private OrdreVirementUnl ov;

    private List<BeneficiaireSubventionPcDTO> beneficiaires;

    /** Nombre de demandes passees au statut VIRE. */
    private int demandesVirees;

    /** true lorsque le seuil de 11 dossiers est atteint : un UNL est attendu. */
    private boolean unlRequis;
}