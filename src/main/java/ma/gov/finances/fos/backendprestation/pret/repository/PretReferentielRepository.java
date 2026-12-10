package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretReferentiel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PretReferentielRepository extends JpaRepository<PretReferentiel, Long> {
    List<PretReferentiel> findByListCodeOrderByDisplayOrderAscIdAsc(String listCode);

    List<PretReferentiel> findByListCodeAndParentCodeOrderByDisplayOrderAscIdAsc(String listCode, String parentCode);

    Optional<PretReferentiel> findByListCodeAndCodeIgnoreCase(String listCode, String code);

    Optional<PretReferentiel> findByListCodeAndParentCodeAndCodeIgnoreCase(String listCode, String parentCode, String code);

    boolean existsByListCode(String listCode);

    void deleteByListCodeAndParentCode(String listCode, String parentCode);
}
