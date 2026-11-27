package ma.gov.finances.fos.backendprestation.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** Confirmation manuelle du niveau scolaire d'apres l'attestation de scolarite. */
@Getter
@Setter
public class NiveauManuelRequest {

    private List<Long> ids;

    /** "2BAC", "1BAC", "TRONC_COMMUN" ou "AUTRE". */
    private String niveau;

    private String utilisateur;
}