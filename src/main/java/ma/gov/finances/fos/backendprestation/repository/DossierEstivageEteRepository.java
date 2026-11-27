package ma.gov.finances.fos.backendprestation.repository;

import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DossierEstivageEteRepository extends JpaRepository<DossierEstivageEte,Long> {

    List<DossierEstivageEte> findDossierEstivageEtesByMatricule(Integer matricule);

    boolean existsByNumeroDossier(String numeroDossier);

    List<DossierEstivageEte> findByAnneeAndDernierStatutIn(int annee,List<String> statuts);

    @Query("SELECT DISTINCT d FROM DossierEstivageEte d " +
            "JOIN d.choix c " +
            "WHERE d.annee = :annee " +
            "AND c.centre.id = :centreId " +
            "AND c.statut = 'SELECTIONNE' " +
            "ORDER BY d.score DESC")
    List<DossierEstivageEte> findByAnneeAndCentreSelectionne(@Param("annee") int annee, @Param("centreId") Long centreId);

    @Query("SELECT d FROM DossierEstivageEte d JOIN d.choix c WHERE c.facture.id = :factureId AND d.annee = :annee AND c.statut = 'SELECTIONNE' ORDER BY d.score DESC")
    List<DossierEstivageEte> findByAnneeAndFactureId(@Param("annee") int annee, @Param("factureId") Long factureId);

    List<DossierEstivageEte> findByAnneeAndIdNotInAndDernierStatutIn(int annee, List<Long> idsTraites, List<String> list);

    List<DossierEstivageEte> findByAnneeAndIdNotInAndDernierStatutNotIn(int annee, List<Long> idsTraites, List<String> list);


    List<DossierEstivageEte> findByRefOv(String ref);

    List<DossierEstivageEte> findByExtourneRefOv(String ref);

    DossierEstivageEte findDossierEstivageEteByNumeroDossier(String numero);

    List<DossierEstivageEte>  findByAnneeAndDernierStatutNotIn(int annee, List<String> statutsActifs);

    List<DossierEstivageEte> findByAnneeAndMatriculeAndDernierStatutIn(int annee,Integer matricule, List<String> rejeteAdherent);
    // Repository
    @EntityGraph(attributePaths = {"choix", "choix.centre", "choix.facture"})
    @Query("select d from DossierEstivageEte d where (:annee is null or d.annee = :annee)")
    List<DossierEstivageEte> findAllForList(@Param("annee") Integer annee);
}
