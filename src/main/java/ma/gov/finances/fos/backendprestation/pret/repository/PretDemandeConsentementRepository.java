package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDemandeConsentement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretDemandeConsentementRepository extends JpaRepository<PretDemandeConsentement, Long> {
    List<PretDemandeConsentement> findByRequestIdOrderByIdAsc(Long requestId);
}
