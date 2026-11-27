package ma.gov.finances.fos.backendprestation.service;

import lombok.Data;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class DossierResult {
    private Long dossierId;
    private String numeroDossier;
    private Integer matricule;
    private String nomAdherent;
    private double score;
    private boolean retraite;
    private String statutFinal;
    private String attribution;
    private String motifRejet;
    private List<ChoixResult> choix;

    public DossierResult(DossierEstivageEte dossier) {
        this.dossierId = dossier.getId();
        this.numeroDossier = dossier.getNumeroDossier();
        this.matricule = dossier.getMatricule();
        this.score = dossier.getScore();
        this.retraite = dossier.getAge() >= 60;

        this.choix = dossier.getChoix().stream()
                .map(ChoixResult::new)
                .collect(Collectors.toList());
    }
}
