package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.model.Profil;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface GestionnaireService {
    // Créer un nouveau gestionnaire (avec mot de passe hashé)
    @Transactional
    Gestionnaire creerGestionnaire(String matricule, String nom, String prenom,
                                   String username, String passwordClair, Profil profil);

    // Authentification
    Optional<Gestionnaire> authentifier(String username, String passwordClair);

    // Changer le mot de passe
    @Transactional
    boolean changerMotDePasse(String auth, String ancienPassword, String nouveauPassword);

    // Réinitialiser le mot de passe (par admin)
    @Transactional
    Gestionnaire reinitialiserMotDePasse(Long id, String nouveauPassword);

    // Désactiver un compte
    @Transactional
    Gestionnaire desactiverCompte(Long id);

    // Activer un compte
    @Transactional
    Gestionnaire activerCompte(Long id);

    // Vérifier les permissions
    boolean peutRejeterOuSelectionner(Gestionnaire gestionnaire);

    boolean peutGenererOV(Gestionnaire gestionnaire);

    boolean peutConsulter(Gestionnaire gestionnaire);

    boolean peutExporter(Gestionnaire gestionnaire);

    boolean estAdmin(Gestionnaire gestionnaire);

    // CRUD standard
    List<Gestionnaire> getAllGestionnaires();

    Optional<Gestionnaire> getGestionnaireById(Long id);

    Optional<Gestionnaire> getGestionnaireByUsername(String username);

    @Transactional
    Gestionnaire updateGestionnaire(Long id, Gestionnaire updatedGestionnaire);

    @Transactional
    Gestionnaire updateMonProfil(String username, String nom, String prenom, String email);

    @Transactional
    void deleteGestionnaire(Long id);
}
