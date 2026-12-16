package ma.gov.finances.fos.backendprestation.pret.repository;

import ma.gov.finances.fos.backendprestation.pret.model.PretDocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PretDocumentVersionRepository extends JpaRepository<PretDocumentVersion, Long> {
    List<PretDocumentVersion> findByRequestDocumentIdOrderByVersionNumberDesc(Long requestDocumentId);
}
