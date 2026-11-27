package ma.gov.finances.fos.backendprestation.service;

import lombok.Data;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class ClassificationResult {
    private int annee;
    private int totalDossiers;
    private int dossiersTraites;
    private int dossiersSelectionnes;
    private int dossiersAttente;
    private int dossiersRejetes;
    private List<DossierResult> dossiersSelectionnesList;
    private List<DossierResult> dossiersAttenteList;
    private List<DossierResult> dossiersRejetesList;
    private Map<String, Object> statistiques;

    public ClassificationResult(int annee) {
        this.annee = annee;
        this.dossiersSelectionnesList = new ArrayList<>();
        this.dossiersAttenteList = new ArrayList<>();
        this.dossiersRejetesList = new ArrayList<>();
        this.statistiques = new HashMap<>();
    }

    public void ajouterDossierSelectionne(DossierEstivageEte dossier, String attribution) {
        DossierResult dr = new DossierResult(dossier);
        dr.setAttribution(attribution);
        dr.setStatutFinal("SELECTIONNE");
        dossiersSelectionnesList.add(dr);
        dossiersSelectionnes++;
        dossiersTraites++;
    }

    public void ajouterDossierAttente(DossierEstivageEte dossier) {
        DossierResult dr = new DossierResult(dossier);
        dr.setStatutFinal("REJETE_APRES_SELECTION");
        dr.setMotifRejet("Score insuffisant");
        dossiersAttenteList.add(dr);
        dossiersAttente++;
        dossiersTraites++;
    }

    public void ajouterDossierRejete(DossierEstivageEte dossier, String motif) {
        DossierResult dr = new DossierResult(dossier);
        dr.setStatutFinal("REJETE_APRES_SELECTION");
        dr.setMotifRejet("Score insuffisant");
        dossiersRejetesList.add(dr);
        dossiersRejetes++;
        dossiersTraites++;
    }
}

