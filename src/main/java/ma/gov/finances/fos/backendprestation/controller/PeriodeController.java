package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Periode;
import ma.gov.finances.fos.backendprestation.service.PeriodeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periodes")
public class PeriodeController {
    private final PeriodeService periodeService;

    public PeriodeController(PeriodeService periodeService) {
        this.periodeService = periodeService;
    }

    @PreAuthorize("isAuthenticated()")

    @GetMapping("/ete/2026/typeLogement/{typeLogement}")
    public ResponseEntity<List<Periode>> getAllPeriodes(@PathVariable String typeLogement){
        List<Periode> periodes=periodeService.getAllPeriodesByTypeLogement(typeLogement);
        return ResponseEntity.ok(periodes);
    }
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/{id}")
    public ResponseEntity<Periode> getPeriodeById(@PathVariable Long id) throws ElementNotFoundException {
        Periode periode=periodeService.getPeriodeById(id);
        return ResponseEntity.ok(periode);
    }
    @PreAuthorize("isAuthenticated()")

    @PostMapping
    public ResponseEntity<Periode> savePeriode(@RequestBody Periode periode){
        Periode periode1=periodeService.savePeriode(periode);
        return ResponseEntity.status(HttpStatus.CREATED).body(periode1);
    }
    @PreAuthorize("isAuthenticated()")

    @PutMapping("/{id}")
    public ResponseEntity<Periode> updatePeriode(@PathVariable Long id,@RequestBody Periode periode) throws ElementNotFoundException {
        Periode periode1=periodeService.updatePeriode(id,periode);
        return ResponseEntity.ok(periode1);
    }
    @PreAuthorize("isAuthenticated()")

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePeriode(@PathVariable Long id){
        periodeService.deletePeriodeById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
