package ma.gov.finances.fos.backendprestation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Réponse brute du gateway : { isError, errorMessage, result: { eleveData: {...} } }. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReponseMassar {

    private Boolean isError;
    private String errorMessage;
    private Result result;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Result {
        private EleveData eleveData;
        public EleveData getEleveData() { return eleveData; }
        public void setEleveData(EleveData v) { this.eleveData = v; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EleveData {
        private String codeEleve;
        private String nomEleveFr;
        private String prenomEleveFr;
        private String dateNaisEleve;
        private String codeNiveau;
        private String codeEtablissement;
        private String moyenneGenerale;

        /** Le gateway renvoie ce champ avec une majuscule initiale. */
        @JsonProperty("AnneeScolaire")
        private String anneeScolaire;

        private String nomEtablissementFr;
        private String libelleEtablissement;

        public String getCodeEleve() { return codeEleve; }
        public void setCodeEleve(String v) { this.codeEleve = v; }
        public String getNomEleveFr() { return nomEleveFr; }
        public void setNomEleveFr(String v) { this.nomEleveFr = v; }
        public String getPrenomEleveFr() { return prenomEleveFr; }
        public void setPrenomEleveFr(String v) { this.prenomEleveFr = v; }
        public String getDateNaisEleve() { return dateNaisEleve; }
        public void setDateNaisEleve(String v) { this.dateNaisEleve = v; }
        public String getCodeNiveau() { return codeNiveau; }
        public void setCodeNiveau(String v) { this.codeNiveau = v; }
        public String getCodeEtablissement() { return codeEtablissement; }
        public void setCodeEtablissement(String v) { this.codeEtablissement = v; }
        public String getMoyenneGenerale() { return moyenneGenerale; }
        public void setMoyenneGenerale(String v) { this.moyenneGenerale = v; }
        public String getAnneeScolaire() { return anneeScolaire; }
        public void setAnneeScolaire(String v) { this.anneeScolaire = v; }
        public String getNomEtablissementFr() { return nomEtablissementFr; }
        public void setNomEtablissementFr(String v) { this.nomEtablissementFr = v; }
        public String getLibelleEtablissement() { return libelleEtablissement; }
        public void setLibelleEtablissement(String v) { this.libelleEtablissement = v; }

        public String etablissement() {
            return nomEtablissementFr != null ? nomEtablissementFr : libelleEtablissement;
        }
    }

    public Boolean getIsError() { return isError; }
    public void setIsError(Boolean v) { this.isError = v; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String v) { this.errorMessage = v; }
    public Result getResult() { return result; }
    public void setResult(Result v) { this.result = v; }
}