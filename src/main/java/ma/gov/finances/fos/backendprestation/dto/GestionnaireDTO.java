package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;
import ma.gov.finances.fos.backendprestation.model.Profil;

import java.time.LocalDateTime;

@Data
public class GestionnaireDTO {
    private Long id;
    private String matricule;

    private String nom;

    private String prenom;

    private String username;

    private String password; // Sera hashé

    private Profil profil;

    private String email;

    private boolean actif = true;

    private LocalDateTime derniereConnexion;

    private LocalDateTime dateModification;
    private LocalDateTime dateCreation;

}
