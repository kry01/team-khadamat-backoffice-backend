package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Adherent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
 public interface AdherentRepository extends JpaRepository<Adherent,Long> {
    Adherent findAdherentByMatricule(Integer ppr);

    Adherent findAdherentByEmail(String email);
}
