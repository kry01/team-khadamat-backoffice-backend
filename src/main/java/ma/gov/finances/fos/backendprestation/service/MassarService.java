package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.config.MassarProperties;
import ma.gov.finances.fos.backendprestation.dto.InfoMassarDTO;
import ma.gov.finances.fos.backendprestation.model.DemandeSubventionPc;
import ma.gov.finances.fos.backendprestation.repository.DemandeSubventionPcRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MassarService {

    private final MassarClient client;
    private final MassarProperties props;
    private final DemandeSubventionPcRepository repository;

    public MassarService(MassarClient client,
                         MassarProperties props,
                         DemandeSubventionPcRepository repository) {
        this.client = client;
        this.props = props;
        this.repository = repository;
    }

    public InfoMassarDTO verifier(String code, String annee) {
        return client.interroger(normaliser(code), annee(annee));
    }

    /**
     * Verifie un lot de codes et enregistre le niveau obtenu sur les demandes
     * correspondantes, pour que le classement n'ait pas a le redemander.
     */
    @Transactional
    public List<InfoMassarDTO> verifierLot(List<String> codes, String annee) {
        String an = annee(annee);

        List<String> aTraiter = codes.stream()
                .map(this::normaliser)
                .filter(c -> !c.isBlank())
                .distinct()
                .limit(props.getLotMax())
                .toList();

        List<InfoMassarDTO> resultats = new ArrayList<>(aTraiter.size());
        for (String code : aTraiter) {
            InfoMassarDTO info = client.interroger(code, an);
            resultats.add(info);
            if (info.trouve()) {
                enregistrer(info);
            }
        }
        return resultats;
    }

    /**
     * Confirmation manuelle du niveau, d'apres l'attestation de scolarite.
     * Le gestionnaire ouvre la piece et tranche : c'est la preuve qui fait foi.
     * Sert tant que l'acces au gateway Massar n'est pas ouvert, et reste
     * utile ensuite pour les cas ou Massar ne repond pas.
     */
    @Transactional
    public int definirNiveauManuel(List<Long> ids, String niveau, String utilisateur) {
        String valeur = niveau == null ? "" : niveau.trim().toUpperCase();
        if (valeur.isBlank()) return 0;

        int traitees = 0;
        for (Long id : ids) {
            DemandeSubventionPc demande = repository.findById(id).orElse(null);
            if (demande == null) continue;

            demande.setNiveauScolaire(valeur);
            demande.setNiveauCertain(Boolean.TRUE);
            demande.setNiveauVerifieLe(LocalDateTime.now());
            demande.setNiveauVerifiePar(
                    (utilisateur == null || utilisateur.isBlank()) ? "MANUEL" : utilisateur);

            repository.save(demande);
            traitees++;
        }
        return traitees;
    }

    private void enregistrer(InfoMassarDTO info) {
        repository.findByCodeMassar(info.codeMassar()).forEach(demande -> {
            demande.setNiveauScolaire(info.niveau());
            demande.setCodeNiveauBrut(info.codeNiveauBrut());
            demande.setNiveauCertain(info.niveauCertain());
            demande.setNiveauVerifieLe(LocalDateTime.now());
            demande.setNiveauVerifiePar("MASSAR");
            if (info.etablissement() != null) {
                demande.setEtablissement(info.etablissement());
            }
            repository.save(demande);
        });
    }

    private String normaliser(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }

    private String annee(String demandee) {
        return (demandee == null || demandee.isBlank())
                ? props.getAnneeScolaire()
                : demandee.trim();
    }
}