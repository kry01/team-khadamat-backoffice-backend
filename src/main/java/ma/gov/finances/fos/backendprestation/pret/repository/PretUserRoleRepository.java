package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretUserRoleRepository extends JpaRepository<PretUserRole, Long> {
    List<PretUserRole> findByGestionnaireId(Long gestionnaireId);
    boolean existsByRoleId(Long roleId);
    long countByRoleId(Long roleId);
    void deleteByGestionnaireId(Long gestionnaireId);
}
