package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretPrestation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PretPrestationRepository extends JpaRepository<PretPrestation, Long> {
    List<PretPrestation> findAllByOrderByDisplayOrderAscIdAsc();
    List<PretPrestation> findByTypeIdOrderByDisplayOrderAscIdAsc(Long typeId);
    Optional<PretPrestation> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByTypeId(Long typeId);
    long countByTypeId(Long typeId);
}
