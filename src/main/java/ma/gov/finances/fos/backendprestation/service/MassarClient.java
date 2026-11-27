package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.config.MassarProperties;
import ma.gov.finances.fos.backendprestation.dto.InfoMassarDTO;
import ma.gov.finances.fos.backendprestation.dto.ReponseMassar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@Component
public class MassarClient {

    private static final Logger log = LoggerFactory.getLogger(MassarClient.class);

    private final RestTemplate rest;
    private final MassarProperties props;
    private final MassarTokenService tokens;
    private final NiveauScolaireMapper mapper;

    public MassarClient(@Qualifier("massarRestTemplate") RestTemplate rest,
                        MassarProperties props,
                        MassarTokenService tokens,
                        NiveauScolaireMapper mapper) {
        this.rest = rest;
        this.props = props;
        this.tokens = tokens;
        this.mapper = mapper;
    }

    /** Interroge le gateway pour un code Massar, avec un seul réessai sur 401. */
    public InfoMassarDTO interroger(String code, String annee) {
        InfoMassarDTO resultat = appeler(code, annee, false);
        if ("AUTH".equals(resultat.erreur())) {
            resultat = appeler(code, annee, true);
        }
        return resultat;
    }

    private InfoMassarDTO appeler(String code, String annee, boolean tokenNeuf) {
        String token = tokens.token(tokenNeuf);
        if (token == null) {
            return InfoMassarDTO.echec(code, annee, "Authentification au service Massar impossible");
        }

        HttpHeaders entetes = new HttpHeaders();
        entetes.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        entetes.setAccept(List.of(MediaType.APPLICATION_JSON));
        entetes.set("X-Request-Id", UUID.randomUUID().toString());

        String url = UriComponentsBuilder.fromUriString(props.getDonneesUrl())
                .queryParam("codeEleve", code)
                .queryParam("AnneeScolaire", annee)
                .toUriString();

        try {
            ResponseEntity<ReponseMassar> reponse = rest.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(entetes), ReponseMassar.class);

            ReponseMassar corps = reponse.getBody();
            if (corps == null) {
                return InfoMassarDTO.echec(code, annee, "Réponse vide du service Massar");
            }
            if (Boolean.TRUE.equals(corps.getIsError())) {
                String message = corps.getErrorMessage();
                return InfoMassarDTO.echec(code, annee,
                        message != null ? message : "Données non trouvées");
            }

            ReponseMassar.EleveData eleve =
                    corps.getResult() == null ? null : corps.getResult().getEleveData();
            if (eleve == null) {
                return InfoMassarDTO.echec(code, annee,
                        "Aucune donnée d'élève pour cette année scolaire");
            }

            NiveauScolaireMapper.Resultat niveau = mapper.traduire(eleve.getCodeNiveau());
            return new InfoMassarDTO(
                    code,
                    eleve.getAnneeScolaire() != null ? eleve.getAnneeScolaire() : annee,
                    true,
                    niveau.niveau(),
                    niveau.certain(),
                    eleve.getCodeNiveau(),
                    eleve.getNomEleveFr(),
                    eleve.getPrenomEleveFr(),
                    eleve.getMoyenneGenerale(),
                    eleve.etablissement(),
                    null
            );

        } catch (HttpClientErrorException.Unauthorized e) {
            return InfoMassarDTO.echec(code, annee, "AUTH");
        } catch (HttpClientErrorException e) {
            return InfoMassarDTO.echec(code, annee, "HTTP " + e.getStatusCode().value());
        } catch (Exception e) {
            log.warn("Appel Massar en échec pour {} : {}", code, e.getMessage());
            return InfoMassarDTO.echec(code, annee, "Service injoignable");
        }
    }
}