package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PretDemandeRepository extends JpaRepository<PretDemande, Long> {
    List<PretDemande> findAllByOrderByIdDesc();
    List<PretDemande> findByMatriculeOrderByIdDesc(Integer matricule);
    List<PretDemande> findByMatriculeIsNull();
    long countByVersionIdIn(Collection<Long> versionIds);
}
