package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDemandeStatutHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretDemandeStatutHistoriqueRepository extends JpaRepository<PretDemandeStatutHistorique, Long> {
    List<PretDemandeStatutHistorique> findByRequestIdOrderByActionAtUtcDescIdDesc(Long requestId);
}
