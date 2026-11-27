package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrdreVirementUnlRepository extends JpaRepository<OrdreVirementUnl, UUID> {

    List<OrdreVirementUnl> findByPrestationAndRefContaining(String prestation, String annee);

    OrdreVirementUnl findOrdreVirementUnlByRef(String ref);
}
