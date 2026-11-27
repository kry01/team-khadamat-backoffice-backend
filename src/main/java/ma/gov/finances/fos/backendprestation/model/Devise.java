package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;

@Entity
@Table(name = "devise")
public class Devise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code; // ex: MAD, EUR, USD

    @Column(nullable = false)
    private String libelle; // ex: "Dirham marocain", "Euro"

    /**
     * Taux de change vers le Dhs (MAD) : 1 unité de cette devise = tauxChange Dhs.
     * Pour MAD lui-même, tauxChange doit toujours valoir 1.
     */
    @Column(nullable = false)
    private double tauxChange;

    /**
     * Devise sélectionnée par défaut dans les formulaires (MAD normalement).
     * Un seul enregistrement doit porter parDefaut = true.
     */
    @Column(nullable = false)
    private boolean parDefaut = false;

    @Column(nullable = false)
    private boolean actif = true;

    protected Devise() {
        // constructeur JPA
    }

    public Devise(String code, String libelle, double tauxChange, boolean parDefaut) {
        this.code = code;
        this.libelle = libelle;
        this.tauxChange = tauxChange;
        this.parDefaut = parDefaut;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getTauxChange() {
        return tauxChange;
    }

    public void setTauxChange(double tauxChange) {
        this.tauxChange = tauxChange;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    public void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
