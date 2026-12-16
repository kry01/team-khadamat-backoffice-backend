package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretEcheance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretEcheanceRepository extends JpaRepository<PretEcheance, Long> {
    List<PretEcheance> findByScheduleIdOrderByNumberAsc(Long scheduleId);
}
