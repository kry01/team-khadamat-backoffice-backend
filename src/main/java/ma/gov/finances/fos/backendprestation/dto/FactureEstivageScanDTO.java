package ma.gov.finances.fos.backendprestation.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;


public class FactureEstivageScanDTO {
    private Long id; // AJOUT

    @NotNull(message = "La date d'entrée est obligatoire")
    private LocalDate dateEntree;

    @NotNull(message = "La date de départ est obligatoire")
    private LocalDate dateDepart;

    @NotNull(message = "Le montant par nuitée est obligatoire")
    @DecimalMin(value = "0.01", message = "Le montant par nuitée doit être supérieur à 0")
    private Double montantParNuitee;

    private double montantRembourse;
    private double nbJoursRembourse;
    private boolean valide=true;

    @NotBlank(message = "La devise est obligatoire")
    private String devise;

    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }


    public FactureEstivageScanDTO() {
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

    public boolean estValide() {
        return dateEntree != null && dateDepart != null
                && dateDepart.isAfter(dateEntree)
                && montantParNuitee != null && montantParNuitee > 0
                && devise != null && !devise.isBlank();
    }

    public long getNbNuits() {
        if (dateEntree == null || dateDepart == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dateEntree, dateDepart);
    }



    public double getNbJoursRembourse() {
        return nbJoursRembourse;
    }

    public void setNbJoursRembourse(double nbJoursRembourse) {
        this.nbJoursRembourse = nbJoursRembourse;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    public double getMontantRembourse() {
        return montantRembourse;
    }

    public void setMontantRembourse(double montantRembourse) {
        this.montantRembourse = montantRembourse;
    }

    public double getMontantTotal() {
        return getNbNuits() * (montantParNuitee != null ? montantParNuitee : 0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}