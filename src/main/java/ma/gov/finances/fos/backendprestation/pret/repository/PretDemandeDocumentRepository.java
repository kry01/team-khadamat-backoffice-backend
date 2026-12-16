package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDemandeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretDemandeDocumentRepository extends JpaRepository<PretDemandeDocument, Long> {
    List<PretDemandeDocument> findByRequestIdOrderByIdAsc(Long requestId);
}
