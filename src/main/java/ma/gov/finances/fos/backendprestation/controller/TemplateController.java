package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.TemplatePrestation;
import ma.gov.finances.fos.backendprestation.service.TemplateService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final TemplateService templateService;
    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;

    }

    @GetMapping
    public ResponseEntity<List<TemplatePrestation>> getAllTemplates() {
        List<TemplatePrestation> templatePrestations = templateService.getAllActiveTemplates();
        return ResponseEntity.ok(templatePrestations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TemplatePrestation> getTemplateById(@PathVariable Long id) throws ElementNotFoundException {
        TemplatePrestation templatePrestation = templateService.getTemplateById(id);
        return ResponseEntity.ok(templatePrestation);
    }

    @PostMapping
    public ResponseEntity<TemplatePrestation> SaveTemplate(@RequestBody TemplatePrestation template) {
        TemplatePrestation templatePrestation = templateService.saveTemplate(template);
        return ResponseEntity.ok(templatePrestation);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TemplatePrestation> updateTemplate(@PathVariable Long id,@RequestBody TemplatePrestation template) throws ElementNotFoundException {
        TemplatePrestation templatePrestation = templateService.updateTemplate(id,template);
        return ResponseEntity.ok(templatePrestation);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
       templateService.deleteTemplateById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
