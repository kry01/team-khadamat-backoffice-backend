package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.PhaseDossier;
import ma.gov.finances.fos.backendprestation.service.PhaseDossierService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/phases")
public class PhaseDossierController {
    private final PhaseDossierService phaseDossierService;

    public PhaseDossierController(PhaseDossierService phaseDossierService) {
        this.phaseDossierService = phaseDossierService;
    }
    @PreAuthorize("isAuthenticated()")

    @GetMapping
    public ResponseEntity<List<PhaseDossier>> getPhases(){
        List<PhaseDossier> phaseDossiers=phaseDossierService.getAllPhases();
        return ResponseEntity.ok(phaseDossiers);
    }
    @PreAuthorize("isAuthenticated()")

    @PostMapping("/{prestationId}/suivante")
    public ResponseEntity<Void> passerPhaseSuivante(@PathVariable Long prestationId) throws CantProceedException {
        phaseDossierService.passerPhaseSuivante(prestationId);
        return ResponseEntity.ok().build();
    }
}
