package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretRolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretRolePermissionRepository extends JpaRepository<PretRolePermission, Long> {
    List<PretRolePermission> findByRoleId(Long roleId);
    List<PretRolePermission> findByRoleIdIn(List<Long> roleIds);
    void deleteByRoleId(Long roleId);
}
