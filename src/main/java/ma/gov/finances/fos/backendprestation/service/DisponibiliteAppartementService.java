package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.DisponibiliteAppartement;

import java.time.LocalDate;
import java.util.List;

public interface DisponibiliteAppartementService {
    List<DisponibiliteAppartement> getAllDisponibiliteAppartements();
    DisponibiliteAppartement getDisponibiliteAppartementById(Long id) throws ElementNotFoundException;
    DisponibiliteAppartement updateDisponibiliteAppartement(Long id, DisponibiliteAppartement disponibiliteAppartement) throws ElementNotFoundException;
    DisponibiliteAppartement saveDisponibiliteAppartement(DisponibiliteAppartement disponibiliteAppartement);
    void deleteDisponibiliteAppartementById(Long id);

    // Méthode pour récupérer les disponibilités par centre
    List<DisponibiliteAppartement> getByCentreEstivage(Long centreId);

    boolean isAppartementDisponible(Long appartementId, LocalDate dateDebut, LocalDate dateFin);

    // Méthode pour récupérer les disponibilités futures
    List<DisponibiliteAppartement> getDisponibilitesFutures();
}
