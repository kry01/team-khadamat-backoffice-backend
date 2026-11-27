package ma.gov.finances.fos.backendprestation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration du gateway Massar, préfixe « massar. » dans application.properties. */
@ConfigurationProperties(prefix = "massar")
public class MassarProperties {

    private String baseUrl;
    private String clientId;
    private String clientSecret;
    private String scope = "massar_eleves_donnes";
    private String anneeScolaire;
    private int timeoutSeconds = 60;
    private int lotMax = 200;
    private boolean verifierTls = false;

    public String getTokenUrl()   { return baseUrl + "/token"; }
    public String getDonneesUrl() { return baseUrl + "/eleves-services/v1/eleves/donnees"; }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String v) { this.baseUrl = v; }
    public String getClientId() { return clientId; }
    public void setClientId(String v) { this.clientId = v; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String v) { this.clientSecret = v; }
    public String getScope() { return scope; }
    public void setScope(String v) { this.scope = v; }
    public String getAnneeScolaire() { return anneeScolaire; }
    public void setAnneeScolaire(String v) { this.anneeScolaire = v; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int v) { this.timeoutSeconds = v; }
    public int getLotMax() { return lotMax; }
    public void setLotMax(int v) { this.lotMax = v; }
    public boolean isVerifierTls() { return verifierTls; }
    public void setVerifierTls(boolean v) { this.verifierTls = v; }
}