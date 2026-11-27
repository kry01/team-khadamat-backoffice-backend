package ma.gov.finances.fos.backendprestation.repository;

import jakarta.persistence.LockModeType;
import ma.gov.finances.fos.backendprestation.model.Pret;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PretRepository extends JpaRepository<Pret,Long> {
    Pret getPretByTitre(String titre);
    List<Pret> getPretsByTemplatePrestationId(Long templatePrestationId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pret p WHERE p.id = :id")
    Optional<Pret> findByIdWithLock(@Param("id") Long id);

    boolean existsByCodePrefixe(String codePrefixe);
}
