package ma.gov.finances.fos.backendprestation.model;


import jakarta.persistence.*;

import java.time.LocalDate;
@Entity
@Table(name = "facture_estivage_scan")
public class FactureEstivageScan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierEstivageEte dossier;

    @Column(name = "date_entree", nullable = false)
    private LocalDate dateEntree;

    @Column(name = "date_depart", nullable = false)
    private LocalDate dateDepart;

    @Column(name = "montant_par_nuitee", nullable = false)
    private Double montantParNuitee;

    @Column(name = "ordre", nullable = false)
    private Integer ordre;

    @Column
    private boolean valide=true;

    @Column
    private double montantRembourse;
    @Column
    private double nbJoursRembourse;

    public Double getTotalRembourse() {
        return totalRembourse;
    }

    public void setTotalRembourse(Double totalRembourse) {
        this.totalRembourse = totalRembourse;
    }

    public String getDevise() {
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
    }

    public Double getTauxChange() {
        return tauxChange;
    }

    public void setTauxChange(Double tauxChange) {
        this.tauxChange = tauxChange;
    }

    @Column( nullable = false)
    private Double totalRembourse; // dans la devise d'origine de la facture, éditable par le gestionnaire

    @Column(name = "devise", nullable = false)
    private String devise; // code devise, ex: MAD, EUR, USD

    @Column(name = "taux_change", nullable = false)
    private Double tauxChange; // taux devise -> MAD, figé au moment de la soumission / dernière modification



    public FactureEstivageScan() {
    }

    public FactureEstivageScan(DossierEstivageEte dossier, LocalDate dateEntree, LocalDate dateDepart,
                               Double montantParNuitee, String devise, Double tauxChange, Integer ordre) {
        this.dossier = dossier;
        this.dateEntree = dateEntree;
        this.dateDepart = dateDepart;
        this.montantParNuitee = montantParNuitee;
        this.devise = devise;
        this.tauxChange = tauxChange;
        this.ordre = ordre;
    }

    // Getters / setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DossierEstivageEte getDossier() {
        return dossier;
    }

    public void setDossier(DossierEstivageEte dossier) {
        this.dossier = dossier;
    }

    public LocalDate getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(LocalDate dateEntree) {
        this.dateEntree = dateEntree;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDate dateDepart) {
        this.dateDepart = dateDepart;
    }

    public Double getMontantParNuitee() {
        return montantParNuitee;
    }

    public void setMontantParNuitee(Double montantParNuitee) {
        this.montantParNuitee = montantParNuitee;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }


    public double getNbJoursRembourse() {
        return nbJoursRembourse;
    }

    public void setNbJoursRembourse(double nbJoursRembourse) {
        this.nbJoursRembourse = nbJoursRembourse;
    }

    public double getMontantRembourse() {
        return montantRembourse;
    }

    public void setMontantRembourse(double montantRembourse) {
        this.montantRembourse = montantRembourse;
    }
}