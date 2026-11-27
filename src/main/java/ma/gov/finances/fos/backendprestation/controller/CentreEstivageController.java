package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.model.CentreEstivage;
import ma.gov.finances.fos.backendprestation.service.CentreEstivageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/centre-estivages")
public class CentreEstivageController {
    private final CentreEstivageService centreEstivageService;

    public CentreEstivageController(CentreEstivageService centreEstivageService) {
        this.centreEstivageService = centreEstivageService;
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<CentreEstivage>> getAllCentresEstivage(){
        List<CentreEstivage> centreEstivages=centreEstivageService.getAllCentreEstivages();
        return ResponseEntity.ok(centreEstivages);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<CentreEstivage> getCentreEstivage(@PathVariable Long id){
        CentreEstivage centreEstivage=centreEstivageService.getCentreEstivage(id);
        return ResponseEntity.ok(centreEstivage);
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<CentreEstivage> saveCentreEstivage(@RequestBody CentreEstivage centreEstivage){
        CentreEstivage savedCentreEstivage=centreEstivageService.saveCentreEstivage(centreEstivage);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCentreEstivage);
    }
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<CentreEstivage> updateCentreEstivage(@PathVariable Long id,@RequestBody CentreEstivage centreEstivage){
        CentreEstivage savedCentreEstivage=centreEstivageService.updateCentreEstivage(id,centreEstivage);
        return ResponseEntity.status(HttpStatus.OK).body(savedCentreEstivage);
    }
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<CentreEstivage> deleteCentreEstivage(@PathVariable Long id){
   centreEstivageService.deleteCentreEstivage(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/disponibles")
    public ResponseEntity<List<CentreEstivage>> getCentresDisponibles() {
        List<CentreEstivage> centres = centreEstivageService.getCentresDisponibles();
        return ResponseEntity.ok(centres);
    }

    @GetMapping("/ville/{ville}")
    public ResponseEntity<List<CentreEstivage>> getByVille(@PathVariable String ville) {
        List<CentreEstivage> centres = centreEstivageService.getByVille(ville);
        return ResponseEntity.ok(centres);
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<CentreEstivage>> getByRegion(@PathVariable String region) {
        List<CentreEstivage> centres = centreEstivageService.getByRegion(region);
        return ResponseEntity.ok(centres);
    }
}

