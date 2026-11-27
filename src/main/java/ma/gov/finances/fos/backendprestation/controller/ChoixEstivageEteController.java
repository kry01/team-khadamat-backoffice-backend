package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.model.ChoixEstivageEte;
import ma.gov.finances.fos.backendprestation.service.ChoixEstivageEteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/choix-estivage-ete")
public class ChoixEstivageEteController {

    private static final Logger logger = LoggerFactory.getLogger(ChoixEstivageEteController.class);

    private final ChoixEstivageEteService choixEstivageEteService;

    public ChoixEstivageEteController(ChoixEstivageEteService choixEstivageEteService) {
        this.choixEstivageEteService = choixEstivageEteService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ChoixEstivageEte>> getAllChoixEstivageEtes() {
        return ResponseEntity.ok(choixEstivageEteService.getAllChoixEstivageEtes());
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ChoixEstivageEte> getChoixEstivageEteById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(choixEstivageEteService.getChoixEstivageEteById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ChoixEstivageEte> createChoixEstivageEte(@RequestBody ChoixEstivageEte choixEstivageEte) {
        return ResponseEntity.ok(choixEstivageEteService.saveChoixEstivageEte(choixEstivageEte));
    }
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<ChoixEstivageEte> updateChoixEstivageEte(
            @PathVariable Long id,
            @RequestBody ChoixEstivageEte choixEstivageEte) {
        try {
            return ResponseEntity.ok(choixEstivageEteService.updateChoixEstivageEte(id, choixEstivageEte));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChoixEstivageEte(@PathVariable Long id) {
        choixEstivageEteService.deleteChoixEstivageEte(id);
        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dossier/{dossierId}")
    public ResponseEntity<List<ChoixEstivageEte>> getChoixByDossierId(@PathVariable Long dossierId) {
        return ResponseEntity.ok(choixEstivageEteService.getChoixByDossierId(dossierId));
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/list")
    @Transactional
    public ResponseEntity<?> createChoixList(@RequestBody List<ChoixEstivageEte> choixList) {
        try {
            logger.info("Reception d'une liste de {} choix", choixList.size());

            if (choixList == null || choixList.isEmpty()) {
                return ResponseEntity.badRequest().body("La liste des choix est vide");
            }

            // Vérifier que tous les choix ont le même dossier
            Long dossierId = null;
            for (ChoixEstivageEte choix : choixList) {
                if (choix.getDossier() == null || choix.getDossier().getId() == null) {
                    return ResponseEntity.badRequest()
                            .body("Tous les choix doivent être associés à un dossier");
                }

                if (dossierId == null) {
                    dossierId = choix.getDossier().getId();
                } else if (!dossierId.equals(choix.getDossier().getId())) {
                    return ResponseEntity.badRequest()
                            .body("Tous les choix doivent appartenir au même dossier");
                }
            }

            // Appeler le service
            choixEstivageEteService.createChoixList(choixList, dossierId);

            // Réponse de succès
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", choixList.size() + " choix enregistrés avec succès");
            response.put("dossierId", dossierId);
            response.put("count", choixList.size());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Erreur lors de l'enregistrement des choix", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (Exception e) {
            logger.error("Erreur inattendue lors de l'enregistrement des choix", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Erreur interne du serveur");
            errorResponse.put("error", e.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}