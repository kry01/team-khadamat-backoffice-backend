package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretEvaluationRegle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretEvaluationRegleRepository extends JpaRepository<PretEvaluationRegle, Long> {
    List<PretEvaluationRegle> findByRequestIdOrderByIdAsc(Long requestId);
}
