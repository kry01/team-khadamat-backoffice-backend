package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.ChoixEstivageEte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChoixEstivageEteRepository extends JpaRepository<ChoixEstivageEte, Long> {

    @Query("SELECT c FROM ChoixEstivageEte c WHERE c.dossier.id = :dossierId ORDER BY c.numeroPriorite ASC")
    List<ChoixEstivageEte> findByDossierId(@Param("dossierId") Long dossierId);

    @Modifying
    @Query("DELETE FROM ChoixEstivageEte c WHERE c.dossier.id = :dossierId")
    void deleteByDossierId(@Param("dossierId") Long dossierId);

    @Query("SELECT COUNT(c) FROM ChoixEstivageEte c WHERE c.dossier.id = :dossierId")
    long countByDossierId(@Param("dossierId") Long dossierId);
}