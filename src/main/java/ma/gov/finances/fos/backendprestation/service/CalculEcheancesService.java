package ma.gov.finances.fos.backendprestation.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class CalculEcheancesService {

    // Classe pour représenter une échéance
    public static class Echeance {
        private int numero;
        private Date date;
        private double montantEcheance;
        private double capitalRembourse;
        private double interets;
        private double capitalRestant;
        private String periodeType; // Toujours "BIM"

        public Echeance(int numero, Date date, double montantEcheance,
                        double capitalRembourse, double interets,
                        double capitalRestant, String periodeType) {
            this.numero = numero;
            this.date = date;
            this.montantEcheance = montantEcheance;
            this.capitalRembourse = capitalRembourse;
            this.interets = interets;
            this.capitalRestant = capitalRestant;
            this.periodeType = periodeType;
        }

        // Getters
        public int getNumero() { return numero; }
        public Date getDate() { return date; }
        public double getMontantEcheance() { return montantEcheance; }
        public double getCapitalRembourse() { return capitalRembourse; }
        public double getInterets() { return interets; }
        public double getCapitalRestant() { return capitalRestant; }
        public String getPeriodeType() { return periodeType; }

        // Format pour l'API avec date ISO pour le frontend
        public Map<String, Object> toMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat sdfISO = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");

            map.put("numero", numero);
            map.put("date", sdf.format(date)); // Format lisible
            map.put("dateISO", sdfISO.format(date)); // Format ISO pour JavaScript
            map.put("montantEcheance", Math.round(montantEcheance * 100.0) / 100.0);
            map.put("capitalRembourse", Math.round(capitalRembourse * 100.0) / 100.0);
            map.put("interets", Math.round(interets * 100.0) / 100.0);
            map.put("capitalRestant", Math.round(capitalRestant * 100.0) / 100.0);
            map.put("periodeType", periodeType);
            return map;
        }
    }

    // Méthode pour déterminer la première échéance bimestrielle
    public static Date calculerPremiereEcheanceBimestrielle(Date dateCreation) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dateCreation);

        int jour = cal.get(Calendar.DAY_OF_MONTH);
        int mois = cal.get(Calendar.MONTH);
        int annee = cal.get(Calendar.YEAR);

        // Règles selon la période de création
        if ((mois == Calendar.JANUARY && jour >= 1 && jour <= 21)) {
            // 1-21 janvier → 28/29 février (même année)
            cal.set(annee, Calendar.FEBRUARY, 1);
            // Définir le dernier jour de février (gère les années bissextiles)
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            return cal.getTime();
        }
        else if ((mois == Calendar.JANUARY && jour >= 22) ||
                (mois == Calendar.FEBRUARY) ||
                (mois == Calendar.MARCH && jour <= 21)) {
            // 22 janvier - 21 mars → 30 avril (même année)
            cal.set(annee, Calendar.APRIL, 30);
            return cal.getTime();
        }
        else if ((mois == Calendar.MARCH && jour >= 22) ||
                (mois == Calendar.APRIL) ||
                (mois == Calendar.MAY && jour <= 21)) {
            // 22 mars - 21 mai → 30 juin (même année)
            cal.set(annee, Calendar.JUNE, 30);
            return cal.getTime();
        }
        else if ((mois == Calendar.MAY && jour >= 22) ||
                (mois == Calendar.JUNE) ||
                (mois == Calendar.JULY && jour <= 21)) {
            // 22 mai - 21 juillet → 31 août (même année)
            cal.set(annee, Calendar.AUGUST, 31);
            return cal.getTime();
        }
        else if ((mois == Calendar.JULY && jour >= 22) ||
                (mois == Calendar.AUGUST) ||
                (mois == Calendar.SEPTEMBER && jour <= 21)) {
            // 22 juillet - 21 septembre → 31 octobre (même année)
            cal.set(annee, Calendar.OCTOBER, 31);
            return cal.getTime();
        }
        else if ((mois == Calendar.SEPTEMBER && jour >= 22) ||
                (mois == Calendar.OCTOBER) ||
                (mois == Calendar.NOVEMBER && jour <= 21)) {
            // 22 septembre - 21 novembre → 31 décembre (même année)
            cal.set(annee, Calendar.DECEMBER, 31);
            return cal.getTime();
        }
        else if ((mois == Calendar.NOVEMBER && jour >= 22) ||
                (mois == Calendar.DECEMBER)) {
            // 22 novembre - 31 décembre → 28/29 février (année suivante)
            cal.set(annee + 1, Calendar.FEBRUARY, 1);
            // Définir le dernier jour de février (gère les années bissextiles)
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            return cal.getTime();
        }

        // Cas par défaut (ne devrait jamais arriver avec les règles ci-dessus)
        return calculerPremiereEcheanceBimestrielleDefaut(dateCreation);
    }

    // Méthode auxiliaire pour l'ancienne logique (en cas de besoin)
    private static Date calculerPremiereEcheanceBimestrielleDefaut(Date dateCreation) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dateCreation);

        int moisActuel = cal.get(Calendar.MONTH);
        int annee = cal.get(Calendar.YEAR);

        // Les mois pour les échéances bimestrielles (fin de mois)
        int[] moisBim = {Calendar.FEBRUARY, Calendar.APRIL, Calendar.JUNE,
                Calendar.AUGUST, Calendar.OCTOBER, Calendar.DECEMBER};

        // Trouver le prochain mois bimestriel
        int prochainMois = -1;
        for (int mois : moisBim) {
            if (mois > moisActuel) {
                prochainMois = mois;
                break;
            }
        }

        // Si on est après décembre, prendre février de l'année suivante
        if (prochainMois == -1) {
            prochainMois = Calendar.FEBRUARY;
            annee++;
        }

        cal.set(annee, prochainMois, 1);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));

        return cal.getTime();
    }
    // Méthode principale simplifiée - Tout en bimestriel
    public static List<Map<String, Object>> calculerTableauAmortissementBimestriel(
            double capitalInitial, double taux, Date dateCreation,
            int nombreEcheances) {

        Date premiereEcheance = calculerPremiereEcheanceBimestrielle(dateCreation);
        List<Echeance> echeances = calculerEcheancesBimestrielles(
                capitalInitial, taux, premiereEcheance, nombreEcheances
        );

        // Convertir en format pour l'API
        return echeances.stream()
                .map(Echeance::toMap)
                .collect(Collectors.toList());
    }

    // Calcul des échéances bimestrielles uniquement
    private static List<Echeance> calculerEcheancesBimestrielles(double capitalInitial, double taux,
                                                                 Date premiereEcheance, int nombreEcheances) {
        List<Echeance> echeances = new ArrayList<>();

        double tauxPeriodeBim = (taux / 100.0) / 6;
        double montantEcheanceConstant = calculerMontantEcheanceConstant(
                capitalInitial, tauxPeriodeBim, nombreEcheances
        );

        double capitalRestant = capitalInitial;
        Calendar cal = Calendar.getInstance();
        cal.setTime(premiereEcheance);

        for (int i = 1; i <= nombreEcheances; i++) {
            // Ajouter 2 mois pour chaque nouvelle échéance (bimestriel)
            if (i > 1) {
                cal.add(Calendar.MONTH, 2);
            }

            // S'assurer que c'est le dernier jour du mois
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));

            // Calculs financiers...
            double interets = Math.round(capitalRestant * tauxPeriodeBim * 100.0) / 100.0;
            double capitalRembourse = montantEcheanceConstant - interets;

            if (i == nombreEcheances) {
                capitalRembourse = Math.round(capitalRestant * 100.0) / 100.0;
                double montantFinal = capitalRembourse + interets;

                echeances.add(new Echeance(
                        i, cal.getTime(), Math.round(montantFinal * 100.0) / 100.0,
                        capitalRembourse, interets, capitalRestant, "BIM"
                ));
            } else {
                echeances.add(new Echeance(
                        i, cal.getTime(), montantEcheanceConstant,
                        Math.round(capitalRembourse * 100.0) / 100.0, interets, capitalRestant, "BIM"
                ));

                capitalRestant = Math.round((capitalRestant - capitalRembourse) * 100.0) / 100.0;
            }
        }

        return echeances;
    }
    // Déterminer la séquence des mois bimestriels à partir du mois de départ
    private static int[] getSequenceMoisBimestriel(int moisDepart) {
        // Tous les mois bimestriels possibles
        int[] tousMoisBim = {
                Calendar.FEBRUARY,    // 1
                Calendar.APRIL,       // 3
                Calendar.JUNE,        // 5
                Calendar.AUGUST,      // 7
                Calendar.OCTOBER,     // 9
                Calendar.DECEMBER     // 11
        };

        // Trouver l'index du mois de départ
        int indexDepart = -1;
        for (int i = 0; i < tousMoisBim.length; i++) {
            if (tousMoisBim[i] == moisDepart) {
                indexDepart = i;
                break;
            }
        }

        // Si le mois de départ n'est pas un mois bimestriel standard,
        // trouver le prochain mois bimestriel
        if (indexDepart == -1) {
            for (int i = 0; i < tousMoisBim.length; i++) {
                if (tousMoisBim[i] > moisDepart) {
                    indexDepart = i;
                    break;
                }
            }
            // Si après décembre, commencer par février
            if (indexDepart == -1) {
                indexDepart = 0;
            }
        }

        // Créer la séquence en partant du mois de départ
        int[] sequence = new int[6];
        for (int i = 0; i < 6; i++) {
            sequence[i] = tousMoisBim[(indexDepart + i) % 6];
        }

        return sequence;
    }

    private static double calculerMontantEcheanceConstant(double capital, double tauxPeriode, int nombreEcheances) {
        if (tauxPeriode == 0) {
            return Math.round((capital / nombreEcheances) * 100.0) / 100.0;
        }

        double numerateur = capital * tauxPeriode * Math.pow(1 + tauxPeriode, nombreEcheances);
        double denominateur = Math.pow(1 + tauxPeriode, nombreEcheances) - 1;
        return Math.round((numerateur / denominateur) * 100.0) / 100.0;
    }

    // Méthode pour calculer la durée totale en mois
    public static int calculerDureeTotaleMois(int nombreEcheances) {
        return nombreEcheances * 2; // 2 mois par échéance bimestrielle
    }

    // Méthode de compatibilité avec l'ancien code
    public static List<Map<String, Object>> calculTrimToBimCombine(double capitalInitial, double taux,
                                                                   Date dateCreation, int nombreEcheances) {
        // Maintenant tout est en bimestriel
        return calculerTableauAmortissementBimestriel(
                capitalInitial, taux, dateCreation, nombreEcheances
        );
    }

    // Méthode pour le contrôleur (facade)
    public static List<Map<String, Object>> calculerAmortissement(
            double capitalInitial, double taux, Date dateCreation,
            int nombreEcheances) {

        return calculerTableauAmortissementBimestriel(
                capitalInitial, taux, dateCreation, nombreEcheances
        );
    }

    // Méthode utilitaire pour debug/log
    public static void afficherTableauAmortissement(List<Map<String, Object>> tableau) {
        System.out.println("\n=== TABLEAU D'AMORTISSEMENT BIMESTRIEL ===");
        System.out.println("Nombre d'échéances: " + tableau.size());
        System.out.println("Durée totale: " + (tableau.size() * 2) + " mois");
        System.out.println("---------------------------------------------------------------");
        System.out.printf("%-8s %-12s %-15s %-15s %-12s %-15s%n",
                "Échéance", "Date", "Montant", "Capital", "Intérêts", "Restant");
        System.out.println("---------------------------------------------------------------");

        for (Map<String, Object> echeance : tableau) {
            System.out.printf("%-8d %-12s %-15.2f %-15.2f %-12.2f %-15.2f%n",
                    (int) echeance.get("numero"),
                    echeance.get("date"),
                    (double) echeance.get("montantEcheance"),
                    (double) echeance.get("capitalRembourse"),
                    (double) echeance.get("interets"),
                    (double) echeance.get("capitalRestant"));
        }
        System.out.println("---------------------------------------------------------------");

        // Calculer les totaux
        double totalMontant = tableau.stream()
                .mapToDouble(e -> (double) e.get("montantEcheance"))
                .sum();
        double totalCapital = tableau.stream()
                .mapToDouble(e -> (double) e.get("capitalRembourse"))
                .sum();
        double totalInterets = tableau.stream()
                .mapToDouble(e -> (double) e.get("interets"))
                .sum();

        System.out.printf("TOTAUX: Montant: %.2f | Capital: %.2f | Intérêts: %.2f%n",
                totalMontant, totalCapital, totalInterets);
    }
}