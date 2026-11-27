package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.TemplatePrestation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TemplateRepository extends JpaRepository<TemplatePrestation,Long> {
    List<TemplatePrestation> findTemplatePrestationsByCode(String code);
    List<TemplatePrestation> findTemplatePrestationsByActive(boolean active);
}
