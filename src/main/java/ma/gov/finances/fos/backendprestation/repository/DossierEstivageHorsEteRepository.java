package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.DossierEstivageHorsEte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DossierEstivageHorsEteRepository extends JpaRepository<DossierEstivageHorsEte,Long>  {

    List<DossierEstivageHorsEte> findDossierEstivageHorsEtesByMatricule(Integer matricule);

    boolean existsByNumeroDossier(String numeroDossier);

    List<DossierEstivageHorsEte> findByAnneeAndDernierStatutIn(int annee,List<String> statuts);

    @Query("SELECT d FROM DossierEstivageHorsEte d WHERE d.numeroDossier = :numero")
    DossierEstivageHorsEte findDossierEstivageHorsEteByNumeroDossier(@Param("numero") String numero);

}
