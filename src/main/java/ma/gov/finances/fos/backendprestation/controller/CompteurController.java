package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.model.CompteurOV;
import ma.gov.finances.fos.backendprestation.repository.CompteurOVRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compteurs")
public class CompteurController {
    private final  CompteurOVRepository compteurOVRepository;

    public CompteurController(CompteurOVRepository compteurOVRepository) {
        this.compteurOVRepository = compteurOVRepository;
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @GetMapping("/{type}")
    public ResponseEntity<CompteurOV> getCompteurOV(@PathVariable String type){
        CompteurOV compteurOV= compteurOVRepository.findCompteurOVByType(type);
        return ResponseEntity.ok(compteurOV);
    }

    @PreAuthorize("hasAnyRole('ADMIN','DAF')")
    @PostMapping("/{type}//increment")
    public ResponseEntity<CompteurOV> incrementerCompteur(@PathVariable String type){
        CompteurOV compteurOV =compteurOVRepository.findCompteurOVByType(type);
        compteurOV.setDernierNumero(compteurOV.getDernierNumero()+1);
        compteurOV=compteurOVRepository.save(compteurOV);
        return ResponseEntity.ok(compteurOV);
    }
}
