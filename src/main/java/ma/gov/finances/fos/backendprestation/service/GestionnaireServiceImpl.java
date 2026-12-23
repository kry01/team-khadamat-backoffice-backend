// GestionnaireService.java
package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.model.Profil;
import ma.gov.finances.fos.backendprestation.repository.GestionnaireRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class GestionnaireServiceImpl implements GestionnaireService {
    private static final String DUMMY = "$2a$12$abcdefghijklmnopqrstuuK3yG8yq1x3C0v1l8Z6mQ3m0wq0wq0wq"; // hash bidon valide

    private final GestionnaireRepository gestionnaireRepository;
    private final PasswordEncoder passwordEncoder;

    public GestionnaireServiceImpl(GestionnaireRepository gestionnaireRepository,
                                   PasswordEncoder passwordEncoder) {
        this.gestionnaireRepository = gestionnaireRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Créer un nouveau gestionnaire (avec mot de passe hashé)
    @Transactional
    @Override
    public Gestionnaire creerGestionnaire(String matricule, String nom, String prenom,
                                          String username, String passwordClair, Profil profil) {

        if (gestionnaireRepository.existsByUsername(username)) {
            throw new RuntimeException("Nom d'utilisateur déjà existant");
        }

        if (gestionnaireRepository.existsByMatricule(matricule)) {
            throw new RuntimeException("Matricule déjà existant");
        }

        // Hashage du mot de passe avec BCrypt
        String passwordHash = passwordEncoder.encode(passwordClair);

        Gestionnaire gestionnaire = new Gestionnaire(matricule, nom, prenom,
                username, passwordHash, profil);

        return gestionnaireRepository.save(gestionnaire);
    }


    // Authentification

    public Optional<Gestionnaire> authentifier(String username, String pwd) {
        Optional<Gestionnaire> opt = gestionnaireRepository.findByUsername(username);
        if (opt.isEmpty()) {
            passwordEncoder.matches(pwd, DUMMY);
            return Optional.empty();
        }
        Gestionnaire g = opt.get();
        if (!g.isActif()) return Optional.empty();
        if (g.getVerrouJusqua() != null && g.getVerrouJusqua().isAfter(LocalDateTime.now())) return Optional.empty();

        if (passwordEncoder.matches(pwd, g.getPassword())) {
            g.setTentativesEchec(0); g.setVerrouJusqua(null);
            g.setDerniereConnexion(LocalDateTime.now());
            gestionnaireRepository.save(g);
            return Optional.of(g);
        }
        g.setTentativesEchec(g.getTentativesEchec() + 1);
        if (g.getTentativesEchec() >= 5) g.setVerrouJusqua(LocalDateTime.now().plusMinutes(15));
        gestionnaireRepository.save(g);
        return Optional.empty();
    }
//    @Override
//    public Optional<Gestionnaire> authentifier(String username, String passwordClair) {
//        Optional<Gestionnaire> optGestionnaire = gestionnaireRepository.findByUsername(username);
//
//        if (optGestionnaire.isPresent()) {
//            Gestionnaire gestionnaire = optGestionnaire.get();
//
//            if (!gestionnaire.isActif()) {
//                return Optional.empty();
//            }
//
//            // Vérification du mot de passe avec BCrypt
//            if (passwordEncoder.matches(passwordClair, gestionnaire.getPassword())) {
//                gestionnaire.setDerniereConnexion(LocalDateTime.now());
//                gestionnaireRepository.save(gestionnaire);
//                return Optional.of(gestionnaire);
//            }
//        }
//
//        return Optional.empty();
//    }


    // Changer le mot de passe
    @Transactional
    @Override
    public boolean changerMotDePasse(String auth, String ancienPassword, String nouveauPassword) {
        Optional<Gestionnaire> optGestionnaire = gestionnaireRepository.findByUsername(auth);

        if (optGestionnaire.isPresent()) {
            Gestionnaire gestionnaire = optGestionnaire.get();

            // Vérification de l'ancien mot de passe
            if (passwordEncoder.matches(ancienPassword, gestionnaire.getPassword())) {
                // Hashage du nouveau mot de passe
                gestionnaire.setPassword(passwordEncoder.encode(nouveauPassword));
                gestionnaire.setDateModification(LocalDateTime.now());
                gestionnaireRepository.save(gestionnaire);
                return true;
            }
        }

        return false;
    }


    // Réinitialiser le mot de passe (par admin)
    @Transactional
    @Override

    public Gestionnaire reinitialiserMotDePasse(Long id, String nouveauPassword) {
        Gestionnaire gestionnaire = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gestionnaire non trouvé"));

        // Hashage du nouveau mot de passe
        gestionnaire.setPassword(passwordEncoder.encode(nouveauPassword));
        gestionnaire.setDateModification(LocalDateTime.now());

        return gestionnaireRepository.save(gestionnaire);
    }

    // Désactiver un compte
    @Transactional
    @Override

    public Gestionnaire desactiverCompte(Long id) {
        Gestionnaire gestionnaire = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gestionnaire non trouvé"));

        gestionnaire.setActif(false);
        gestionnaire.setDateModification(LocalDateTime.now());

        return gestionnaireRepository.save(gestionnaire);
    }

    // Activer un compte
    @Transactional
    @Override
    public Gestionnaire activerCompte(Long id) {
        Gestionnaire gestionnaire = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gestionnaire non trouvé"));

        gestionnaire.setActif(true);
        gestionnaire.setDateModification(LocalDateTime.now());

        return gestionnaireRepository.save(gestionnaire);
    }

    // Vérifier les permissions
    @Override

    public boolean peutRejeterOuSelectionner(Gestionnaire gestionnaire) {
        return gestionnaire.getProfil() == Profil.ADMIN ||
                gestionnaire.getProfil() == Profil.DPS;
    }
    @Override

    public boolean peutGenererOV(Gestionnaire gestionnaire) {
        return gestionnaire.getProfil() == Profil.ADMIN ||
                gestionnaire.getProfil() == Profil.DAF;
    }


    @Override

    public boolean peutConsulter(Gestionnaire gestionnaire) {
        return true; // Tous les profils peuvent consulter
    }

    @Override

    public boolean peutExporter(Gestionnaire gestionnaire) {
        return true; // Tous les profils peuvent exporter
    }

    @Override

    public boolean estAdmin(Gestionnaire gestionnaire) {
        return gestionnaire.getProfil() == Profil.ADMIN;
    }

    // CRUD standard
    @Override

    public List<Gestionnaire> getAllGestionnaires() {
        return gestionnaireRepository.findAll();
    }

    @Override

    public Optional<Gestionnaire> getGestionnaireById(Long id) {
        return gestionnaireRepository.findById(id);
    }

    @Override


    public Optional<Gestionnaire> getGestionnaireByUsername(String username) {
        return gestionnaireRepository.findByUsername(username);
    }

    @Override

    @Transactional
    public Gestionnaire updateGestionnaire(Long id, Gestionnaire updatedGestionnaire) {
        Gestionnaire existing = gestionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gestionnaire non trouvé"));

        existing.setNom(updatedGestionnaire.getNom());
        existing.setPrenom(updatedGestionnaire.getPrenom());
        existing.setEmail(updatedGestionnaire.getEmail());
        existing.setProfil(updatedGestionnaire.getProfil());
        existing.setDateModification(LocalDateTime.now());

        return gestionnaireRepository.save(existing);
    }

    @Override
    @Transactional
    public Gestionnaire updateMonProfil(String username, String nom, String prenom, String email) {
        Gestionnaire existing = gestionnaireRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Gestionnaire non trouvé"));

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }

        existing.setNom(nom.trim());
        existing.setPrenom(prenom.trim());
        existing.setEmail(email != null && !email.isBlank() ? email.trim() : null);
        existing.setDateModification(LocalDateTime.now());

        return gestionnaireRepository.save(existing);
    }

    @Transactional
    @Override
    public void deleteGestionnaire(Long id) {
        gestionnaireRepository.deleteById(id);
    }
}