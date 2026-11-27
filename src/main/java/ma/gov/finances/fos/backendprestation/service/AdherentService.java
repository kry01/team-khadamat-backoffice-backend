package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Adherent;

import java.util.List;

public interface AdherentService {
    List<Adherent> getAllAdherents();
    Adherent getAdherentById(Long id) throws ElementNotFoundException;
    Adherent updateAdherent(Long id, Adherent adherent) throws ElementNotFoundException;
    Adherent saveAdherent(Adherent adherent) ;
    void deleteAdherentById(Long id);
    Adherent getAdherentByNumPpr(Integer ppr);

    Adherent getAdherentByEmail(String email);

    Boolean adherentAvecImpayes(Integer matricule);
}
