package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PretRoleRepository extends JpaRepository<PretRole, Long> {
    List<PretRole> findAllByOrderByIdAsc();
    Optional<PretRole> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByParentRoleId(Long parentRoleId);
}
