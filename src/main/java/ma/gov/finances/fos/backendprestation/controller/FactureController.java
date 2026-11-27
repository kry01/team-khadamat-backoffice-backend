package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Facture;
import ma.gov.finances.fos.backendprestation.service.FactureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factures")
public class FactureController {
    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<Facture>> getAllFactures() {
        List<Facture> factures = factureService.getAllFactures();
        return ResponseEntity.status(HttpStatus.OK).body(factures);
    }
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/{id}")
    public ResponseEntity<Facture> getFactureById(@PathVariable Long id) throws ElementNotFoundException {
        Facture facture = factureService.getFactureById(id);
        return ResponseEntity.status(HttpStatus.OK).body(facture);
    }
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/code/{code}")
    public ResponseEntity<Facture> getFactureByNumero(@PathVariable String code) {
        Facture facture = factureService.getFactureByCode(code);
        return ResponseEntity.status(HttpStatus.OK).body(facture);
    }
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/disponibles")
    public ResponseEntity<List<Facture>> getCentresDisponibles() {
        List<Facture> centres = factureService.getFacturesDisponibles();
        return ResponseEntity.ok(centres);
    }
    @PreAuthorize("isAuthenticated()")

    @PostMapping
    public ResponseEntity<Facture> saveFacture(@RequestBody Facture facture) {
        Facture facture1 = factureService.saveFacture(facture);
        return ResponseEntity.status(HttpStatus.CREATED).body(facture1);
    }
    @PreAuthorize("isAuthenticated()")

    @PutMapping("/{id}")
    public ResponseEntity<Facture> updateFacture(@PathVariable Long id, @RequestBody Facture facture) throws ElementNotFoundException {
        Facture updatedFacture = factureService.updateFacture(id, facture);
        return ResponseEntity.status(HttpStatus.OK).body(updatedFacture);
    }
    @PreAuthorize("isAuthenticated()")

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFacture(@PathVariable Long id) {
        factureService.deleteFactureById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
