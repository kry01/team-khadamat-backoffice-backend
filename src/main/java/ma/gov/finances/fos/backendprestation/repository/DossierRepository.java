package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Dossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DossierRepository extends JpaRepository<Dossier,Long> {
    Dossier getDossierByNumeroDossier(String numeroDossier);


    List<Dossier> findDossiersByAdherentId(String adherentId);

    List<Dossier> findDossiersByPretId(Long pretId);

    List<Dossier> findDossiersByCodeTemplate(String code);

    boolean existsByNumeroDossier(String numeroDossier);

//    @Query("SELECT MAX(d.numeroDossier) FROM Dossier d WHERE d.pret.codePrefixe = :prefixe")
//    Optional<String> findLastNumeroByPrefixe(@Param("prefixe") String prefixe);
}
