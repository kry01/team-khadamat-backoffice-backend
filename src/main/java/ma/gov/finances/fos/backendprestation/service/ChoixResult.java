package ma.gov.finances.fos.backendprestation.service;

import lombok.Data;
import ma.gov.finances.fos.backendprestation.model.ChoixEstivageEte;

@Data
public class ChoixResult {
    private int priorite;
    private String type;
    private String nom;
    private boolean disponible;
    private boolean attribue;

    public ChoixResult(ChoixEstivageEte choix) {
        this.priorite = choix.getNumeroPriorite();
        if (choix.getCentre() != null) {
            this.type = "CENTRE";
            this.nom = choix.getCentre().getNom();
            this.disponible = choix.getCentre().isDisponible();
        } else if (choix.getFacture() != null) {
            this.type = "FACTURE";
            this.nom = "Remboursement " + choix.getFacture().getTypeFacture();
            this.disponible = choix.getFacture().isActif();
        }
        this.attribue = "SELECTIONNE".equals(choix.getStatut());
    }
}
