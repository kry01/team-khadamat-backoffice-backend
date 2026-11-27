package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactureRepository extends JpaRepository<Facture,Long> {
    Facture findFactureByCode(String code);

    List<Facture> findByAnneeAndActifTrue(int annee);

    List<Facture> findFacturesByActif(boolean b);
}
