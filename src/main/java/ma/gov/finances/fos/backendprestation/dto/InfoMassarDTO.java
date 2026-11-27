package ma.gov.finances.fos.backendprestation.dto;

/** Résultat exposé au back-office, un par code Massar. */
public record InfoMassarDTO(
        String codeMassar,
        String annee,
        boolean trouve,
        String niveau,            // 2BAC, 1BAC, TRONC_COMMUN, AUTRE, INCONNU
        boolean niveauCertain,    // false = déduit d'un libellé non répertorié
        String codeNiveauBrut,
        String nom,
        String prenom,
        String moyenne,
        String etablissement,
        String erreur
) {
    public static InfoMassarDTO echec(String code, String annee, String erreur) {
        return new InfoMassarDTO(code, annee, false, null, false,
                null, null, null, null, null, erreur);
    }
}