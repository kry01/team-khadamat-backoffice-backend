package ma.gov.finances.fos.backendprestation.model;

/** Statuts back-office de la prestation (tableau des statuts de la spec). */
public final class StatutSubventionPc {

    public static final String ENVOYE = "ENVOYE";
    public static final String REJETE_NOUVEAU_SCAN = "REJETE_NOUVEAU_SCAN";
    public static final String RESCAN = "RESCAN";
    public static final String REJETE_METIER = "REJETE_METIER";
    public static final String SELECTIONNE = "SELECTIONNE";
    public static final String VALIDE = "VALIDE";
    public static final String ENVOI_DAF = "ENVOI_DAF";
    public static final String RETOUR_DAF = "RETOUR_DAF";
    public static final String VISE = "VISE";
    public static final String VIRE = "VIRE";

    private StatutSubventionPc() {
    }

    /** Traduction back-office vers front-office. */
    public static String statutFrontOffice(String statut) {
        if (statut == null) return null;
        return switch (statut) {
            case ENVOYE, RESCAN -> "Envoyé";
            case REJETE_NOUVEAU_SCAN -> "Rejeté pour nouveau scan";
            case REJETE_METIER -> "Rejeté";
            case SELECTIONNE, VALIDE, ENVOI_DAF, RETOUR_DAF, VISE -> "En cours de traitement";
            case VIRE -> "Viré";
            default -> statut;
        };
    }
}