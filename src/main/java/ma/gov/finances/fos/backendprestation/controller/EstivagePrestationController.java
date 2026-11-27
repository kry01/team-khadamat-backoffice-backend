package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;
import ma.gov.finances.fos.backendprestation.service.EstivagePrestationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estivage-prestations")
public class EstivagePrestationController {
    private final EstivagePrestationService estivagePrestationService;

    public EstivagePrestationController(EstivagePrestationService estivagePrestationService) {
        this.estivagePrestationService = estivagePrestationService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<EstivagePrestation>> getAllEstivagePrestation(){
        List<EstivagePrestation> centreEstivages=estivagePrestationService.getAllEstivagePrestations();
        return ResponseEntity.ok(centreEstivages);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<EstivagePrestation> getEstivagePrestation(@PathVariable Long id){
        EstivagePrestation centreEstivage=estivagePrestationService.getEstivagePrestation(id);
        return ResponseEntity.ok(centreEstivage);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/template/{id}")
    public ResponseEntity<EstivagePrestation> getEstivagePrestationByTemplate(@PathVariable Long id){
        EstivagePrestation centreEstivage=estivagePrestationService.getEstivagePrestationByTemplate(id);
        return ResponseEntity.ok(centreEstivage);
    }
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping
    public ResponseEntity<EstivagePrestation> saveEstivagePrestation(@RequestBody EstivagePrestation centreEstivage){
        EstivagePrestation savedEstivagePrestation=estivagePrestationService.saveEstivagePrestation(centreEstivage);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEstivagePrestation);
    }
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<EstivagePrestation> updateEstivagePrestation(@PathVariable Long id,@RequestBody EstivagePrestation estivage){
        EstivagePrestation savedEstivagePrestation=estivagePrestationService.updateEstivagePrestation(id,estivage);
        return ResponseEntity.status(HttpStatus.OK).body(savedEstivagePrestation);
    }
    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<EstivagePrestation> deleteEstivagePrestation(@PathVariable Long id){
        estivagePrestationService.deleteEstivagePrestation(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}

