package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Appartement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppartementRepository extends JpaRepository<Appartement,Long> {
    List<Appartement> findAppartementsByCentreEstivageId(Long id);
    List<Appartement> findAppartementsByCentreEstivageIdAndDisponibleTrue(Long id);

    List<Appartement> findByCentreEstivageIdAndDisponibleTrue(Long centreId);

}
