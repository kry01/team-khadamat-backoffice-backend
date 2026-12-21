package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretBaremePrime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PretBaremePrimeRepository extends JpaRepository<PretBaremePrime, Long> {
    List<PretBaremePrime> findAllByOrderByEchelleAscEchelonAsc();
    Optional<PretBaremePrime> findByEchelleAndEchelon(String echelle, String echelon);
}
