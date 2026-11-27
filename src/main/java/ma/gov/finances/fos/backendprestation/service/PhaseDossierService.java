package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.CantProceedException;
import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;
import ma.gov.finances.fos.backendprestation.model.PhaseDossier;
import ma.gov.finances.fos.backendprestation.repository.EstivagePrestationRepository;
import ma.gov.finances.fos.backendprestation.repository.PhaseDossierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhaseDossierService {

    private final PhaseDossierRepository phaseDossierRepository;
    private final EstivagePrestationRepository estivageprestationRepository;

    public PhaseDossierService(PhaseDossierRepository phaseDossierRepository, EstivagePrestationRepository estivageprestationRepository) {
        this.phaseDossierRepository = phaseDossierRepository;
        this.estivageprestationRepository = estivageprestationRepository;
    }

    public List<PhaseDossier> getAllPhases() {
        return phaseDossierRepository.findAll();
    }

    public void passerPhase2() {
        PhaseDossier phase1 = phaseDossierRepository.findPhaseDossierByCode("PHASE1");
        phase1.setActive(false);
        phase1.setStatut("TERMINE");
        phaseDossierRepository.save(phase1);
        PhaseDossier phase2 = phaseDossierRepository.findPhaseDossierByCode("PHASE2");
        phase2.setActive(true);
        phase2.setStatut("EN_COURS");
        phaseDossierRepository.save(phase2);
        System.out.println(phase1);
        System.out.println(phase2);
    }

    public void passerPhaseSuivante(Long prestationId) throws CantProceedException {
        EstivagePrestation estivagePrestation = estivageprestationRepository.findById(prestationId).get();
        PhaseDossier phaseActuelle = estivagePrestation.getPhase();
        String phaseSuivanteStr = switch (phaseActuelle.getCode()) {
            case "PHASE1" -> "PHASE2";
            case "PHASE2" -> "PHASE3";
            case "PHASE3" -> "PHASE4";
            case "PHASE4" -> "FIN";
            default -> "";
        };
        if (phaseSuivanteStr.isEmpty()) {
            throw new CantProceedException("Cette prestation n'a aucune phase");
        } else if (phaseSuivanteStr.equals("FIN")) {
            phaseActuelle.setStatut("TERMINE");
            phaseActuelle.setActive(false);
            phaseDossierRepository.save(phaseActuelle);
        } else {
            PhaseDossier phaseSuivante = phaseDossierRepository.findPhaseDossierByCode(phaseSuivanteStr);
            phaseSuivante.setStatut("EN_COURS");
            phaseSuivante.setActive(true);
            estivagePrestation.setPhase(phaseSuivante);
            phaseActuelle.setStatut("TERMINE");
            phaseActuelle.setActive(false);
            phaseDossierRepository.save(phaseActuelle);
            phaseDossierRepository.save(phaseSuivante);
            estivageprestationRepository.save(estivagePrestation);
        }

    }
}
