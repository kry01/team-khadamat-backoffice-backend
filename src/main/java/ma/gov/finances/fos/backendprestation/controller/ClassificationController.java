package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.service.ClassificationDossiersService;
import ma.gov.finances.fos.backendprestation.service.ClassificationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/classification")
public class ClassificationController {

    @Autowired
    private ClassificationDossiersService classificationService;
    @PreAuthorize("hasAnyRole('ADMIN','DPS')")
    @PostMapping("/lancer/{annee}")
    public ResponseEntity<?> lancerClassification(
            @PathVariable int annee,
            @RequestParam(defaultValue = "false") boolean appliquer) {

        try {
            ClassificationResult result = classificationService.classifierDossiers(annee, appliquer);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", appliquer ?
                    "Classification appliquée avec succès" :
                    "Simulation de classification terminée");
            response.put("resultat", result);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/statistiques/{annee}")
    public ResponseEntity<?> getStatistiques(@PathVariable int annee) {
        try {
            // Logique pour récupérer les statistiques
            return ResponseEntity.ok(Map.of(
                    "annee", annee,
                    "message", "Statistiques disponibles"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}