package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.TemplatePrestation;

import java.util.List;

public interface TemplateService {
    List<TemplatePrestation> getAllTemplates();

    List<TemplatePrestation> getAllActiveTemplates();

    TemplatePrestation getTemplateById(Long id) throws ElementNotFoundException;
    TemplatePrestation updateTemplate(Long id, TemplatePrestation template) throws ElementNotFoundException;
    TemplatePrestation saveTemplate(TemplatePrestation template);
    void deleteTemplateById(Long id);
    
}
