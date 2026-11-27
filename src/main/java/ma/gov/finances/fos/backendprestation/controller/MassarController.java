package ma.gov.finances.fos.backendprestation.controller;

import ma.gov.finances.fos.backendprestation.dto.InfoMassarDTO;
import ma.gov.finances.fos.backendprestation.dto.NiveauManuelRequest;
import ma.gov.finances.fos.backendprestation.dto.VerificationMassarRequest;
import ma.gov.finances.fos.backendprestation.service.MassarService;
import ma.gov.finances.fos.backendprestation.service.MassarTokenService;
import ma.gov.finances.fos.backendprestation.service.NiveauScolaireMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Verification du niveau scolaire aupres du service Massar,
 * pour la prestation "Subvention achat PC/Tablette".
 *
 * Seule la 2e annee du cycle baccalaureat ouvre droit a la subvention
 * (circulaire CIR /26).
 */
@RestController
@RequestMapping("/api/subvention-pc/massar")
public class MassarController {

    private final MassarService service;
    private final MassarTokenService tokens;
    private final NiveauScolaireMapper mapper;

    public MassarController(MassarService service,
                            MassarTokenService tokens,
                            NiveauScolaireMapper mapper) {
        this.service = service;
        this.tokens = tokens;
        this.mapper = mapper;
    }

    /* ------------------------------------------------------------------ */
    /* Diagnostic                                                          */
    /* ------------------------------------------------------------------ */

    /** Test de connexion au gateway : a appeler en premier. */
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/sante")
    public ResponseEntity<Map<String, Object>> sante() {

        boolean ok = tokens.token() != null;

        return ResponseEntity.ok(Map.of("tokenObtenu", ok));
    }

    /** Codes niveau non repertories, a reporter dans NiveauScolaireMapper. */
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/niveaux-inconnus")
    public ResponseEntity<Map<String, Integer>> niveauxInconnus() {

        return ResponseEntity.ok(mapper.codesNonReconnus());
    }

    /* ------------------------------------------------------------------ */
    /* Niveau scolaire                                                     */
    /* ------------------------------------------------------------------ */

    /**
     * Confirmation manuelle du niveau, d'apres l'attestation de scolarite.
     *
     * Utilisee tant que l'acces au gateway Massar n'est pas ouvert, et
     * ensuite pour les dossiers que Massar ne permet pas de trancher.
     * niveau : "2BAC", "1BAC", "TRONC_COMMUN" ou "AUTRE".
     */
    @PreAuthorize("isAuthenticated()")

    @PostMapping("/niveau-manuel")
    public ResponseEntity<Map<String, Integer>> niveauManuel(
            @RequestBody NiveauManuelRequest requete) {

        if (requete.getIds() == null || requete.getIds().isEmpty()
                || requete.getNiveau() == null || requete.getNiveau().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        int n = service.definirNiveauManuel(
                requete.getIds(),
                requete.getNiveau(),
                requete.getUtilisateur()
        );

        return ResponseEntity.ok(Map.of("traitees", n));
    }

    /* ------------------------------------------------------------------ */
    /* Verification Massar                                                 */
    /* ------------------------------------------------------------------ */

    /**
     * Verification groupee, pour l'ensemble d'un onglet du back-office.
     * Le niveau obtenu est enregistre sur les demandes correspondantes.
     */
    @PreAuthorize("isAuthenticated()")

    @PostMapping("/verifier")
    public ResponseEntity<List<InfoMassarDTO>> verifierGroupe(
            @RequestBody VerificationMassarRequest requete) {

        if (requete.getCodes() == null || requete.getCodes().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                service.verifierLot(requete.getCodes(), requete.getAnnee())
        );
    }

    /**
     * Verification d'un code Massar isole.
     *
     * annee : facultative, au format AAAA/AAAA.
     * Par defaut, l'annee scolaire configuree dans application.properties.
     *
     * Declaree en dernier : le chemin {code} capturerait sinon les routes
     * litterales comme /sante ou /niveau-manuel.
     */
    @PreAuthorize("isAuthenticated()")

    @GetMapping("/{code}")
    public ResponseEntity<InfoMassarDTO> verifier(
            @PathVariable String code,
            @RequestParam(required = false) String annee) {

        InfoMassarDTO info = service.verifier(code, annee);

        if (!info.trouve()) {
            return ResponseEntity.status(404).body(info);
        }

        return ResponseEntity.ok(info);
    }
}