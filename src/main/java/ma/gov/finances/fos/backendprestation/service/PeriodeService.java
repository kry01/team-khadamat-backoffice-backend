package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Periode;

import java.util.List;

public interface PeriodeService {
    List<Periode> getAllPeriodes();
    Periode getPeriodeById(Long id) throws ElementNotFoundException;
    Periode updatePeriode(Long id, Periode periode) throws ElementNotFoundException;
    Periode savePeriode(Periode periode);
    void deletePeriodeById(Long id);

    List<Periode> getAllPeriodesByTypeLogement(String typeLogement);
}
