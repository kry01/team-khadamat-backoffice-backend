package ma.gov.finances.fos.backendprestation.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** Requete de verification groupee de codes Massar. */
@Getter
@Setter
public class VerificationMassarRequest {

    private List<String> codes;

    /** Annee scolaire au format AAAA/AAAA. Facultative. */
    private String annee;
}