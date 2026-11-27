package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.dto.BeneficiaireVirementDTO;
import ma.gov.finances.fos.backendprestation.dto.GenerationOVRequest;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.OrdreVirementUnl;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OrdreVirementUnlService {

    List<OrdreVirementUnl> getOrdreVirementUnlList();
    OrdreVirementUnl getOrdreVirementUnlById(UUID id);

    OrdreVirementUnl saveOrdreVirementUnl(OrdreVirementUnl ordreVirementUnl);

    OrdreVirementUnl updateOrdreVirementUnl(UUID id, OrdreVirementUnl ordreVirementUnl);
    void  deleteOrdreVirementUnlById(UUID id);

    OrdreVirementUnl genererOV(GenerationOVRequest request,String auteur) throws Exception;


    boolean peutGenererOVMasse(List<Long> idsDossiers);

    List<OrdreVirementUnl> getAnciensOrdres(String prestation, String annee);

    List<BeneficiaireVirementDTO> getBeneficiairesByRef(String ref);

    OrdreVirementUnl enregistrerCheminsFichiers(UUID id, String cheminOV, String cheminUNL);

    Map<String, String> getContenuFichiers(UUID id) throws IOException;

    Map<String, Boolean> verifierFichiersExistent(UUID id);

    OrdreVirementUnl updateDateOrdreVirement(UUID id, LocalDate dateVirement) throws ElementNotFoundException;

    OrdreVirementUnl getOrdreVirementUnlByRefOv(String ref);
}
