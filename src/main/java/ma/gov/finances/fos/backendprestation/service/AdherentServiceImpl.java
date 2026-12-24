package ma.gov.finances.fos.backendprestation.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.SituationAdherent;
import ma.gov.finances.fos.backendprestation.repository.AdherentRepository;
import ma.gov.finances.fos.backendprestation.repository.PositionAdherentRepository;
import ma.gov.finances.fos.backendprestation.repository.SituationAdherentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@Slf4j
public class AdherentServiceImpl implements AdherentService {
    private final AdherentRepository adherentRepository;
    private final SituationAdherentRepository situationAdherentRepository;
    private final PositionAdherentRepository positionAdherentRepository;

    public AdherentServiceImpl(
            AdherentRepository adherentRepository,
            SituationAdherentRepository situationAdherentRepository,
            PositionAdherentRepository positionAdherentRepository
    ) {
        this.adherentRepository = adherentRepository;
        this.situationAdherentRepository = situationAdherentRepository;
        this.positionAdherentRepository = positionAdherentRepository;
    }

    @Override
    public List<Adherent> getAllAdherents() {
        return adherentRepository.findAll();
    }

    @Override
    public Adherent getAdherentById(Long id) throws ElementNotFoundException {
        Adherent adherent= adherentRepository.findById(id)
                .orElseThrow(()-> new ElementNotFoundException("Aucun adhérent n'a été trouvé"));

        return  adherent;
    }

    @Override
    public Adherent updateAdherent(Long id, Adherent adherent) throws ElementNotFoundException {
        getAdherentById(id);
        adherent.setId(id);
        attachPosition(adherent);
        return adherentRepository.save(adherent);
    }

    @Override
    public Adherent saveAdherent(Adherent adherent) {
        attachPosition(adherent);
        return adherentRepository.save(adherent);
    }

    private void attachPosition(Adherent adherent) {
        if (adherent.getPosition() != null && adherent.getPosition().getPos() != null) {
            positionAdherentRepository.findById(adherent.getPosition().getPos())
                    .ifPresentOrElse(adherent::setPosition, () -> adherent.setPosition(null));
        } else {
            adherent.setPosition(null);
        }
    }

    @Override
    public void deleteAdherentById(Long id) {
        adherentRepository.deleteById(id);
    }

    public Adherent getAdherentByNumPpr(Integer ppr) {
        Adherent adherent = adherentRepository.findAdherentByMatricule(ppr);



        return adherent;
    }




    @Override
    public Adherent getAdherentByEmail(String email) {
        return adherentRepository.findAdherentByEmail(email);
    }

    public Boolean adherentAvecImpayes(Integer matricule){
        SituationAdherent situationAdherent=situationAdherentRepository.findSituationAdherentByMatricule(matricule);
        return situationAdherent.getImpayesCotisation()>0
                || situationAdherent.getImpayesPretsSurPrime()>0
                || situationAdherent.getImpayesPretSurSalaire()>0
                || situationAdherent.getReleve()>0
                || situationAdherent.getResteKaria()>0;
    }

}
