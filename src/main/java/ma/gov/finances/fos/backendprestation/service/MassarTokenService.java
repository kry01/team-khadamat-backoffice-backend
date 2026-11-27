package ma.gov.finances.fos.backendprestation.service;

import jakarta.annotation.PostConstruct;
import ma.gov.finances.fos.backendprestation.config.MassarProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

/** Token client_credentials, conservé jusqu'à son expiration. */
@Service
public class MassarTokenService {

    private static final Logger log = LoggerFactory.getLogger(MassarTokenService.class);

    private final RestTemplate rest;
    private final MassarProperties props;

    private volatile String token;
    private volatile Instant expireA = Instant.EPOCH;

    public MassarTokenService(@Qualifier("massarRestTemplate") RestTemplate rest,
                              MassarProperties props) {
        this.rest = rest;
        this.props = props;
    }

    /** Trace de démarrage : confirme que la configuration est bien lue. */
    @PostConstruct
    void verifierConfiguration() {
        String id = props.getClientId();
        log.info("Massar : url={}, clientId={}, annee={}",
                props.getBaseUrl(),
                (id == null || id.isBlank()) ? "ABSENT"
                        : id.substring(0, Math.min(6, id.length())) + "…",
                props.getAnneeScolaire());
    }

    public String token() {
        return token(false);
    }

    public synchronized String token(boolean forcer) {
        if (!forcer && token != null && Instant.now().isBefore(expireA)) {
            return token;
        }

        String identifiants = Base64.getEncoder().encodeToString(
                (props.getClientId() + ":" + props.getClientSecret())
                        .getBytes(StandardCharsets.UTF_8));

        HttpHeaders entetes = new HttpHeaders();
        entetes.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        entetes.set(HttpHeaders.AUTHORIZATION, "Basic " + identifiants);
        entetes.set("X-Request-Id", UUID.randomUUID().toString());

        MultiValueMap<String, String> corps = new LinkedMultiValueMap<>();
        corps.add("grant_type", "client_credentials");
        corps.add("scope", props.getScope());

        try {
            ResponseEntity<Map> reponse = rest.exchange(
                    props.getTokenUrl(), HttpMethod.POST,
                    new HttpEntity<>(corps, entetes), Map.class);

            Map<?, ?> body = reponse.getBody();
            Object acces = body == null ? null : body.get("access_token");
            if (acces == null) {
                log.error("Réponse de token sans access_token.");
                return null;
            }

            long duree = 3600L;
            Object expires = body.get("expires_in");
            if (expires != null) {
                try {
                    duree = Long.parseLong(expires.toString());
                } catch (NumberFormatException ignore) {
                    // on garde la valeur par défaut
                }
            }

            token = acces.toString();
            // 60 s de marge pour ne pas utiliser un token qui expire en vol
            expireA = Instant.now().plusSeconds(Math.max(duree - 60, 60));
            log.debug("Token Massar obtenu, valide jusqu'à {}", expireA);
            return token;

        } catch (Exception e) {
            log.error("Obtention du token Massar impossible : {}", e.getMessage());
            token = null;
            expireA = Instant.EPOCH;
            return null;
        }
    }
}