// GestionnaireRepository.java
package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.model.Profil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GestionnaireRepository extends JpaRepository<Gestionnaire, Long> {

    Optional<Gestionnaire> findByUsername(String username);

    Optional<Gestionnaire> findByMatricule(String matricule);

    List<Gestionnaire> findByProfil(Profil profil);

    boolean existsByUsername(String username);

    boolean existsByMatricule(String matricule);

    @Query("SELECT g FROM Gestionnaire g WHERE g.actif = true")
    List<Gestionnaire> findAllActifs();

    @Query("SELECT g FROM Gestionnaire g WHERE LOWER(g.nom) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(g.prenom) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(g.username) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Gestionnaire> rechercher(@Param("search") String search);
}