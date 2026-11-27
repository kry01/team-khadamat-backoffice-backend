package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Devise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviseRepository extends JpaRepository<Devise, Long> {

    Optional<Devise> findByCodeIgnoreCase(String code);

    List<Devise> findByActifTrueOrderByCodeAsc();

    Optional<Devise> findByParDefautTrue();

    boolean existsByCodeIgnoreCase(String code);
}
