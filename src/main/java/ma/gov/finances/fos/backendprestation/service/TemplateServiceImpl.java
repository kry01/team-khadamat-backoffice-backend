package ma.gov.finances.fos.backendprestation.service;

import jakarta.transaction.Transactional;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.TemplatePrestation;
import ma.gov.finances.fos.backendprestation.repository.TemplateRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class TemplateServiceImpl implements TemplateService {

    private final TemplateRepository templateRepository;

    public TemplateServiceImpl(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Override
    public List<TemplatePrestation> getAllTemplates() {
        return templateRepository.findAll();
    }

    @Override
    public List<TemplatePrestation> getAllActiveTemplates() {
        return templateRepository.findTemplatePrestationsByActive(true);
    }

    @Override
    public TemplatePrestation getTemplateById(Long id) throws ElementNotFoundException {
        return templateRepository.findById(id).orElseThrow(()-> new ElementNotFoundException("Aucune template trouvée"));
    }

    @Override
    public TemplatePrestation updateTemplate(Long id, TemplatePrestation template) throws ElementNotFoundException {
        getTemplateById(id);
        template.setId(id);
        return templateRepository.save(template);
    }

    @Override
    public TemplatePrestation saveTemplate(TemplatePrestation Template) {
        return templateRepository.save(Template);
    }

    @Override
    public void deleteTemplateById(Long id) {
        templateRepository.deleteById(id);
    }
}
