package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DisponibiliteAppartement;
import ma.gov.finances.fos.backendprestation.repository.DisponibiliteAppartementRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
@Service
public class DisponibiliteAppartementServiceImpl implements DisponibiliteAppartementService{
    private final DisponibiliteAppartementRepository disponibiliteAppartementRepository;

    public DisponibiliteAppartementServiceImpl(DisponibiliteAppartementRepository disponibiliteAppartementRepository) {
        this.disponibiliteAppartementRepository = disponibiliteAppartementRepository;
    }

    @Override
    public List<DisponibiliteAppartement> getAllDisponibiliteAppartements() {
        return disponibiliteAppartementRepository.findAll();
    }

    @Override
    public DisponibiliteAppartement getDisponibiliteAppartementById(Long id) throws ElementNotFoundException {
        return disponibiliteAppartementRepository.findById(id)
                .orElseThrow(()->new ElementNotFoundException("Aucun disponibiliteAppartement n'a été trouvé"));
    }

    @Override
    public DisponibiliteAppartement updateDisponibiliteAppartement(Long id, DisponibiliteAppartement disponibiliteAppartement) throws ElementNotFoundException {
        getDisponibiliteAppartementById(id);
        disponibiliteAppartement.setId(id);
        return disponibiliteAppartementRepository.save(disponibiliteAppartement);
    }

    @Override
    public DisponibiliteAppartement saveDisponibiliteAppartement(DisponibiliteAppartement disponibiliteAppartement) {
        return disponibiliteAppartementRepository.save(disponibiliteAppartement);
    }

    @Override
    public void deleteDisponibiliteAppartementById(Long id) {
        disponibiliteAppartementRepository.deleteById(id);
    }

    // Méthode pour récupérer les disponibilités par centre
    @Override
    public List<DisponibiliteAppartement> getByCentreEstivage(Long centreId) {
        return disponibiliteAppartementRepository.findByAppartement_CentreEstivageId(centreId);
    }

    @Override
    public boolean isAppartementDisponible(Long appartementId, LocalDate dateDebut, LocalDate dateFin) {
        List<DisponibiliteAppartement> disponibilites =
                disponibiliteAppartementRepository.findByAppartementIdAndDateFinGreaterThanEqualAndDateDebutLessThanEqual(
                        appartementId, dateDebut, dateFin
                );
        return !disponibilites.isEmpty();
    }

    // Méthode pour récupérer les disponibilités futures
    @Override
    public List<DisponibiliteAppartement> getDisponibilitesFutures() {
        return disponibiliteAppartementRepository.findByDateFinGreaterThanEqual(LocalDate.now());
    }
}
