package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.SnapshotAdherentEstivage;
import ma.gov.finances.fos.backendprestation.service.SnapshotAdherentEstivageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/snapshot-adherent-estivages")
public class SnapshotAdherentEstivageController {
    private final SnapshotAdherentEstivageService snapshotAdherentEstivageService;

    public SnapshotAdherentEstivageController(SnapshotAdherentEstivageService snapshotAdherentEstivageService) {
        this.snapshotAdherentEstivageService = snapshotAdherentEstivageService;
    }

    @GetMapping
    public ResponseEntity<List<SnapshotAdherentEstivage>> getAllSnapshotAdherentEstivages() {
        List<SnapshotAdherentEstivage> snapshotAdherentEstivages = snapshotAdherentEstivageService.getAllSnapshotAdherentEstivages();
        return ResponseEntity.ok(snapshotAdherentEstivages);
    }

    @GetMapping("/matricule/{matricule}")
    public ResponseEntity<SnapshotAdherentEstivage> getAllSnapshotAdherentEstivageByMatricule(@PathVariable Integer matricule) {
        SnapshotAdherentEstivage snapshotAdherentEstivages = snapshotAdherentEstivageService.getSnapshotAdherentEstivageByMatricule(matricule);
        return ResponseEntity.ok(snapshotAdherentEstivages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SnapshotAdherentEstivage> getSnapshotAdherentEstivageById(@PathVariable Long id) throws ElementNotFoundException {
        SnapshotAdherentEstivage snapshotAdherentEstivage = snapshotAdherentEstivageService.getSnapshotAdherentEstivageById(id);
        return ResponseEntity.ok(snapshotAdherentEstivage);
    }

    @PostMapping
    public ResponseEntity<SnapshotAdherentEstivage> saveSnapshotAdherentEstivage(@RequestBody SnapshotAdherentEstivage snapshotAdherentEstivage) {
        SnapshotAdherentEstivage snapshotAdherentEstivage1 = snapshotAdherentEstivageService.saveSnapshotAdherentEstivage(snapshotAdherentEstivage);
        return ResponseEntity.status(HttpStatus.CREATED).body(snapshotAdherentEstivage1);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SnapshotAdherentEstivage> updateSnapshotAdherentEstivage(@PathVariable Long id, @RequestBody SnapshotAdherentEstivage snapshotAdherentEstivage) throws ElementNotFoundException {
        SnapshotAdherentEstivage snapshotAdherentEstivage1 = snapshotAdherentEstivageService.updateSnapshotAdherentEstivage(id, snapshotAdherentEstivage);
        return ResponseEntity.ok(snapshotAdherentEstivage1);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSnapshotAdherentEstivage(@PathVariable Long id) {
        snapshotAdherentEstivageService.deleteSnapshotAdherentEstivageById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
