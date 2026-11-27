package ma.gov.finances.fos.backendprestation.model;

public enum Profil {
    ADMIN("Administrateur", "Accès total à toutes les fonctionnalités"),
    DPS("Direction Prestations Sociales", "Peut rejeter ou sélectionner des dossiers"),
    DAF("Direction Administrative et Financière", "Peut générer des OV"),
    CONSULTATION("Consultation", "Peut uniquement voir les dossiers et exporter");

    private final String libelle;
    private final String description;

    Profil(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    public String getLibelle() { return libelle; }
    public String getDescription() { return description; }
}