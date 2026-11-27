package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Appartement;
import ma.gov.finances.fos.backendprestation.service.AppartementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appartements")
public class AppartementController {
    private final AppartementService appartementService;

    public AppartementController(AppartementService appartementService) {
        this.appartementService = appartementService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<Appartement>> getAllAppartements(){
        List<Appartement> appartements=appartementService.getAllAppartements();
        return ResponseEntity.ok(appartements);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/centre/{centreId}/disponibles")
        public ResponseEntity<List<Appartement>> getAllDisponiblesAppartements(@PathVariable Long centreId){
            List<Appartement> appartements=appartementService.getAllAppartementsByCentreAndDispo(centreId);
            return ResponseEntity.ok(appartements);
        }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/centre/{centreId}")
    public ResponseEntity<List<Appartement>> getAllAppartementsByCentre(@PathVariable Long centreId){
        List<Appartement> appartements=appartementService.getAllAppartementsByCentre(centreId);
        return ResponseEntity.ok(appartements);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<Appartement> getAppartementById(@PathVariable Long id) throws ElementNotFoundException {
        Appartement appartement=appartementService.getAppartementById(id);
        return ResponseEntity.ok(appartement);
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<Appartement> saveAppartement(@RequestBody Appartement appartement){
        Appartement appartement1=appartementService.saveAppartement(appartement);
        return ResponseEntity.status(HttpStatus.CREATED).body(appartement1);
    }
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<Appartement> updateAppartement(@PathVariable Long id,@RequestBody Appartement appartement) throws ElementNotFoundException {
        Appartement appartement1=appartementService.updateAppartement(id,appartement);
        return ResponseEntity.ok(appartement1);
    }
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppartement(@PathVariable Long id){
        appartementService.deleteAppartementById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
