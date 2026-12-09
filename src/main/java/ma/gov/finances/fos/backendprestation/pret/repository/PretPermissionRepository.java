package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PretPermissionRepository extends JpaRepository<PretPermission, Long> {
    List<PretPermission> findAllByOrderByDisplayOrderAscIdAsc();
    Optional<PretPermission> findByCode(String code);
}
