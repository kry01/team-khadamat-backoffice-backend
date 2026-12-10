package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretPieceJustificative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretPieceJustificativeRepository extends JpaRepository<PretPieceJustificative, Long> {
    List<PretPieceJustificative> findByVersionIdOrderByDisplayOrderAscIdAsc(Long versionId);
    void deleteByVersionId(Long versionId);
}
