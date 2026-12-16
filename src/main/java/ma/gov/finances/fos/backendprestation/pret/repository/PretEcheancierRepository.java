package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretEcheancier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PretEcheancierRepository extends JpaRepository<PretEcheancier, Long> {
    Optional<PretEcheancier> findFirstByContractIdOrderByVersionDesc(Long contractId);
}
