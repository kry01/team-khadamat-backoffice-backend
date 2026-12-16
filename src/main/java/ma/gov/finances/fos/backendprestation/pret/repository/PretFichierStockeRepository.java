package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretFichierStocke;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PretFichierStockeRepository extends JpaRepository<PretFichierStocke, Long> {
}
