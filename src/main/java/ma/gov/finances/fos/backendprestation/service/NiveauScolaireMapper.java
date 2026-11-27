package ma.gov.finances.fos.backendprestation.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Traduit le CD_NIVEAU du referentiel Massar en code interne.
 *
 * Le referentiel suit une structure par prefixe :
 *   106xxxxxxx = primaire (0100, 0202 pour le prescolaire)
 *   2A31/32/33 = 1ere, 2eme, 3eme annee du secondaire collegial
 *   3A31xxxxxx = tronc commun
 *   3A32xxxxxx = 1ere annee du cycle baccalaureat
 *   3A33xxxxxx = 2eme annee du cycle baccalaureat  <-- seul niveau eligible
 *   4A2x, 4B2x = CPGE et BTS
 *
 * Ce decoupage couvre toutes les filieres (sciences physiques, SVT, maths,
 * lettres, sciences economiques, bac professionnel, arts appliques,
 * enseignement originel...) sans avoir a enumerer chaque code.
 */
@Component
public class NiveauScolaireMapper {

    public static final String DEUXIEME_BAC = "2BAC";
    public static final String PREMIERE_BAC = "1BAC";
    public static final String TRONC_COMMUN = "TRONC_COMMUN";
    public static final String COLLEGE = "COLLEGE";
    public static final String PRIMAIRE = "PRIMAIRE";
    public static final String SUPERIEUR = "SUPERIEUR";
    public static final String AUTRE = "AUTRE";
    public static final String INCONNU = "INCONNU";

    /** Codes hors structure par prefixe, listes tels quels dans le referentiel. */
    private static final Map<String, String> CAS_PARTICULIERS = Map.of(
            "MISSIONFR", AUTRE,
            "MISSIONETR", AUTRE,
            "OFPPT", SUPERIEUR,
            "OFPPTV", SUPERIEUR,
            "TRAD", AUTRE
    );

    private final Map<String, AtomicInteger> inconnus = new ConcurrentHashMap<>();

    public record Resultat(String niveau, boolean certain) {}

    public Resultat traduire(String codeNiveau) {
        String brut = codeNiveau == null ? "" : codeNiveau.trim();
        if (brut.isEmpty()) {
            return new Resultat(INCONNU, false);
        }

        String cle = brut.toUpperCase().replaceAll("[\\s\\-_]", "");

        String particulier = CAS_PARTICULIERS.get(cle);
        if (particulier != null) {
            return new Resultat(particulier, true);
        }

        if (cle.length() >= 4) {
            switch (cle.substring(0, 4)) {
                // --- Secondaire qualifiant ---
                case "3A33": return new Resultat(DEUXIEME_BAC, true);
                case "3A32": return new Resultat(PREMIERE_BAC, true);
                case "3A31": return new Resultat(TRONC_COMMUN, true);
                // --- Secondaire collegial ---
                case "2A31":
                case "2A32":
                case "2A33": return new Resultat(COLLEGE, true);
                // --- Superieur : CPGE et BTS ---
                case "4A21":
                case "4A22":
                case "4B21":
                case "4B22": return new Resultat(SUPERIEUR, true);
                default: break;
            }
        }

        // Primaire et prescolaire
        if (cle.startsWith("106") || cle.startsWith("010") || cle.startsWith("020")) {
            return new Resultat(PRIMAIRE, true);
        }

        // Code hors referentiel connu : signale pour completer la table.
        inconnus.computeIfAbsent(brut, k -> new AtomicInteger()).incrementAndGet();
        return new Resultat(AUTRE, false);
    }

    /** Codes rencontres et non reconnus, consultables via l'API. */
    public Map<String, Integer> codesNonReconnus() {
        Map<String, Integer> copie = new TreeMap<>();
        inconnus.forEach((k, v) -> copie.put(k, v.get()));
        return copie;
    }
}