package ma.gov.finances.fos.backendprestation.controller;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageHorsEte;
import ma.gov.finances.fos.backendprestation.service.DossierEstivageHorsEteService;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dossier-estivage-hors-ete")
public class DossierEstivageHorsEteController {
    private final DossierEstivageHorsEteService dossierService;

    public DossierEstivageHorsEteController(DossierEstivageHorsEteService dossierService) {
        this.dossierService = dossierService;
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<DossierEstivageHorsEte>> getAllDossierEstivageHorsEtes() {
        List<DossierEstivageHorsEte> dossiers = dossierService.getAllDossierEstivageHorsEtes();
        return ResponseEntity.status(HttpStatus.OK).body(dossiers);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<DossierEstivageHorsEte> getDossierEstivageEteById(@PathVariable Long id) throws ElementNotFoundException {
        DossierEstivageHorsEte dossier = dossierService.getDossierEstivageHorsEteById(id);
        return ResponseEntity.status(HttpStatus.OK).body(dossier);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/adherent/{matricule}")
    public ResponseEntity<List<DossierEstivageHorsEte>> getDossierEstivageEtesByAdherent(@PathVariable Integer matricule) {
        List<DossierEstivageHorsEte> dossiers = dossierService.getDossierEstivageHorsEtesByAdherent(matricule);
        return ResponseEntity.status(HttpStatus.OK).body(dossiers);
    }

}