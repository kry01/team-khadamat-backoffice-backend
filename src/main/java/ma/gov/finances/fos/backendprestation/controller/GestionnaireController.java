// GestionnaireController.java
package ma.gov.finances.fos.backendprestation.controller;

import jakarta.validation.Valid;
import ma.gov.finances.fos.backendprestation.dto.*;
import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.service.GestionnaireService;
import ma.gov.finances.fos.backendprestation.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/gestionnaires")
public class GestionnaireController {

    @Autowired
    private GestionnaireService gestionnaireService;
    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest req) {
        return gestionnaireService.authentifier(req.getUsername(), req.getPassword())
                .<ResponseEntity<?>>map(g -> ResponseEntity.ok(
                        new AuthResponse(g.getId(), g.getUsername(), g.getNom(), g.getPrenom(),
                                g.getProfil(), g.getMatricule(), jwtService.generer(g))))
                .orElseGet(() -> ResponseEntity.status(401).body("Identifiants invalides"));
    }
    // Authentification
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
//        Optional<Gestionnaire> optGestionnaire = gestionnaireService.authentifier(
//                authRequest.getUsername(),
//                authRequest.getPassword()
//        );
//
//        if (optGestionnaire.isPresent()) {
//            Gestionnaire gestionnaire = optGestionnaire.get();
//            return ResponseEntity.ok(new AuthResponse(
//                    gestionnaire.getId(),
//                    gestionnaire.getUsername(),
//                    gestionnaire.getNom(),
//                    gestionnaire.getPrenom(),
//                    gestionnaire.getProfil(),
//                    gestionnaire.getMatricule()
//            ));
//        } else {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Nom d'utilisateur ou mot de passe incorrect");
//        }
//    }

    // Créer un gestionnaire
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createGestionnaire(@RequestBody GestionnaireDTO dto) {
        try {
            Gestionnaire gestionnaire = gestionnaireService.creerGestionnaire(
                    dto.getMatricule(),
                    dto.getNom(),
                    dto.getPrenom(),
                    dto.getUsername(),
                    dto.getPassword(), // Mot de passe en clair dans la requête
                    dto.getProfil()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToDTO(gestionnaire));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Profil de l'utilisateur connecté
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<GestionnaireDTO> getMe(Authentication auth) {
        return gestionnaireService.getGestionnaireByUsername(auth.getName())
                .map(g -> ResponseEntity.ok(convertToDTO(g)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Mettre à jour ses propres informations (nom, prénom, email)
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication auth, @RequestBody GestionnaireDTO dto) {
        try {
            Gestionnaire result = gestionnaireService.updateMonProfil(
                    auth.getName(),
                    dto.getNom(),
                    dto.getPrenom(),
                    dto.getEmail()
            );
            return ResponseEntity.ok(convertToDTO(result));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Changer le mot de passe
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/me/change-password")
    public ResponseEntity<?> changePassword(Authentication auth, @Valid @RequestBody ChangePasswordRequest r) {
        boolean ok = gestionnaireService.changerMotDePasse(auth.getName(), r.getAncienPassword(), r.getNouveauPassword());
        return ok ? ResponseEntity.ok("Mot de passe modifié")
                : ResponseEntity.badRequest().body("Ancien mot de passe incorrect");
    }


    // Réinitialiser le mot de passe (admin seulement)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id,
                                           @Valid @RequestBody ResetPasswordRequest req) {
        try {
            return ResponseEntity.ok(convertToDTO(
                    gestionnaireService.reinitialiserMotDePasse(id, req.getNouveauPassword())));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Désactiver un compte
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/desactiver")
    public ResponseEntity<?> desactiverCompte(@PathVariable Long id) {
        try {
            Gestionnaire gestionnaire = gestionnaireService.desactiverCompte(id);
            return ResponseEntity.ok(convertToDTO(gestionnaire));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Activer un compte
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/activer")
    public ResponseEntity<?> activerCompte(@PathVariable Long id) {
        try {
            Gestionnaire gestionnaire = gestionnaireService.activerCompte(id);
            return ResponseEntity.ok(convertToDTO(gestionnaire));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Récupérer tous les gestionnaires
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<GestionnaireDTO>> getAllGestionnaires() {
        List<GestionnaireDTO> dtos = gestionnaireService.getAllGestionnaires()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // Récupérer un gestionnaire par ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<GestionnaireDTO> getGestionnaireById(@PathVariable Long id) {
        Optional<Gestionnaire> optGestionnaire = gestionnaireService.getGestionnaireById(id);

        return optGestionnaire
                .map(g -> ResponseEntity.ok(convertToDTO(g)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Mettre à jour un gestionnaire
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateGestionnaire(@PathVariable Long id,
                                                @RequestBody GestionnaireDTO dto) {
        try {
            Gestionnaire updated = new Gestionnaire();
            updated.setNom(dto.getNom());
            updated.setPrenom(dto.getPrenom());
            updated.setEmail(dto.getEmail());
            updated.setProfil(dto.getProfil());

            Gestionnaire result = gestionnaireService.updateGestionnaire(id, updated);
            return ResponseEntity.ok(convertToDTO(result));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Supprimer un gestionnaire
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGestionnaire(@PathVariable Long id) {
        try {
            gestionnaireService.deleteGestionnaire(id);
            return ResponseEntity.ok("Gestionnaire supprimé avec succès");
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Vérifier les permissions
    @GetMapping("/me/permissions")
    public ResponseEntity<PermissionsResponse> mesPermissions(Authentication auth) {
        return gestionnaireService.getGestionnaireByUsername(auth.getName())
                .map(g -> ResponseEntity.ok(new PermissionsResponse(
                        gestionnaireService.peutRejeterOuSelectionner(g),
                        gestionnaireService.peutGenererOV(g),
                        gestionnaireService.peutConsulter(g),
                        gestionnaireService.peutExporter(g),
                        gestionnaireService.estAdmin(g))))
                .orElse(ResponseEntity.notFound().build());
    }

    // Convertir en DTO (sans le mot de passe)
    private GestionnaireDTO convertToDTO(Gestionnaire gestionnaire) {
        GestionnaireDTO dto = new GestionnaireDTO();
        dto.setId(gestionnaire.getId());
        dto.setMatricule(gestionnaire.getMatricule());
        dto.setNom(gestionnaire.getNom());
        dto.setPrenom(gestionnaire.getPrenom());
        dto.setUsername(gestionnaire.getUsername());
        dto.setProfil(gestionnaire.getProfil());
        dto.setEmail(gestionnaire.getEmail());
        dto.setActif(gestionnaire.isActif());
        dto.setDerniereConnexion(gestionnaire.getDerniereConnexion());
        dto.setDateCreation(gestionnaire.getDateCreation());
        // Ne pas inclure le mot de passe
        return dto;
    }
}


