package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.DemandeSubventionPc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface DemandeSubventionPcRepository extends JpaRepository<DemandeSubventionPc, Long> {

    List<DemandeSubventionPc> findByMatricule(Integer matricule);

    List<DemandeSubventionPc> findByAnnee(int annee);

    List<DemandeSubventionPc> findByAnneeAndDernierStatut(int annee, String dernierStatut);

    List<DemandeSubventionPc> findByCodeMassar(String codeMassar);

    Optional<DemandeSubventionPc> findByNumeroDossier(String numeroDossier);

    long countByAnneeAndDernierStatut(int annee, String dernierStatut);
}