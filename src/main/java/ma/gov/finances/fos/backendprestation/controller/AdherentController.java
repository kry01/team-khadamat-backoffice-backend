package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.PositionAdherent;
import ma.gov.finances.fos.backendprestation.model.SituationAdherent;
import ma.gov.finances.fos.backendprestation.repository.PositionAdherentRepository;
import ma.gov.finances.fos.backendprestation.repository.SituationAdherentRepository;
import ma.gov.finances.fos.backendprestation.service.AdherentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/adherents")
public class AdherentController {
    private final AdherentService adherentService;
    private final PositionAdherentRepository positionAdherentRepository;
    private final SituationAdherentRepository situationAdherentRepository;

    public AdherentController(
            AdherentService adherentService,
            PositionAdherentRepository positionAdherentRepository,
            SituationAdherentRepository situationAdherentRepository
    ) {
        this.adherentService = adherentService;
        this.positionAdherentRepository = positionAdherentRepository;
        this.situationAdherentRepository = situationAdherentRepository;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/positions")
    public ResponseEntity<List<PositionAdherent>> getPositions() {
        return ResponseEntity.ok(positionAdherentRepository.findAll());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/situations")
    public ResponseEntity<List<SituationAdherent>> getSituations() {
        return ResponseEntity.ok(situationAdherentRepository.findAll());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<Adherent>> getAdherents(){
        List<Adherent> adherents = adherentService.getAllAdherents();
        return ResponseEntity.ok().body(adherents);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<Adherent> getAdherentById(@PathVariable Long id) throws ElementNotFoundException {
        Adherent adherent = adherentService.getAdherentById(id);
        return ResponseEntity.ok().body(adherent);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/ppr/{ppr}")
    public ResponseEntity<Adherent> getAdherentByPpr(@PathVariable Integer ppr) {
        Adherent adherent = adherentService.getAdherentByNumPpr(ppr);
        return ResponseEntity.ok().body(adherent);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/email/{email}")
    public ResponseEntity<Adherent> getAdherentByEmail(@PathVariable String email) {
        Adherent adherent = adherentService.getAdherentByEmail(email);
        return ResponseEntity.ok().body(adherent);
    }
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<Adherent> saveAdherent(@RequestBody Adherent adherent){
        Adherent savedAdherent=adherentService.saveAdherent(adherent);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAdherent);
    }
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<Adherent> updateAdherent(@PathVariable Long id,@RequestBody Adherent adherent) throws ElementNotFoundException {
        Adherent savedAdherent=adherentService.updateAdherent(id,adherent);
        return ResponseEntity.status(HttpStatus.OK).body(savedAdherent);
    }
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Adherent> deleteAdherent(@PathVariable Long id){
        adherentService.deleteAdherentById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/impayes/{matricule}")
    public ResponseEntity<Boolean> verifierImpayes(@PathVariable Integer matricule){
        Boolean aDesImpayes=adherentService.adherentAvecImpayes(matricule);
        return ResponseEntity.ok(aDesImpayes);
    }
}
