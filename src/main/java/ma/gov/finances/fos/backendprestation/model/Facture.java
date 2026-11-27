package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Facture {
    @Id@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String typeFacture;
    private double montant;
    private String fichier;
    private String statut;
    private int nbBenifRetraite;
    private int nbBenifActif;
    private boolean actif;
    private int annee;
}
