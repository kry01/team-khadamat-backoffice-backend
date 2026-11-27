package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.exception.ElementNotFoundException;
import ma.gov.finances.fos.backendprestation.model.Adherent;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import ma.gov.finances.fos.backendprestation.model.EstivagePrestation;
import ma.gov.finances.fos.backendprestation.repository.AdherentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.time.temporal.ChronoUnit;

@Service
public class ScoreCalculatorService {
    @Autowired
    private AdherentRepository adherentRepository;

    /**
     * Calcule le score d'un adhérent selon la formule de l'Annexe 3
     * Pour les non-retraités : S(i) = [((3 * IA(i)) / (1 + 3 * D(i))) + IB(i)] * (1 + 5% * C(i))
     * Pour les retraités : S(i) = ((3 * IA_age(i)) / (1 + 3 * D(i))) + IB(i)
     *
     * @param dossier Le dossier contenant les informations de l'adhérent
     * @return Le score calculé
     */
    public double calculerScore(DossierEstivageEte dossier, EstivagePrestation prestation) throws ElementNotFoundException {
        // Si c'est un retraité, calculer selon la formule adaptée
        if (estRetraite(dossier.getMatricule())) {

            // NOUVEAU: Calcul pour les retraités basé sur l'âge, nb bénéfices et année dernier bénéfice
            return calculerScoreRetraite(dossier, prestation);
        }

        // Sinon, calculer selon la formule pour les non-retraités
        return calculerScoreNonRetraite(dossier);
    }

    /**
     * Calcule l'âge d'un adhérent à partir de sa date de naissance
     */
    private double calculerAge(DossierEstivageEte dossier, EstivagePrestation prestation) {
        if (adherentRepository.findAdherentByMatricule(dossier.getMatricule()).getPosition().getType().equalsIgnoreCase("dcd")) {
            System.out.println("Age aayd" + prestation.getAgeAyd());
            return prestation.getAgeAyd();
        } else if (dossier.getDateNaissance() == null) {
            return 0.0;
        }
        System.out.println("Age " + ChronoUnit.DAYS.between(dossier.getDateNaissance(), dossier.getDateRef()) / 365.25);

        return ChronoUnit.DAYS.between(dossier.getDateNaissance(), dossier.getDateRef()) / 365.25;
    }

    /**
     * Calcule le score pour un non-retraité selon la formule
     */
    private double calculerScoreNonRetraite(DossierEstivageEte dossier) {
        // Récupérer les variables
        Double anciennete = dossier.getAnciennete(); // A(i)
        Integer anneeDernierBenefice = dossier.getAnneeDernierBenefice(); // B(i)
        Integer nbEnfants = dossier.getNbEnfants(); // C(i)
        Integer nbBenefice = dossier.getNbBenefice(); // D(i)

        // Valeurs par défaut si null
        if (anciennete == null) anciennete = 0.0;
        if (anneeDernierBenefice == null) anneeDernierBenefice = 0;
        if (nbEnfants == null) nbEnfants = 0;
        if (nbBenefice == null) nbBenefice = 0;

        // Calcul de IA(i) - Indicateur d'ancienneté
        double IA = calculerIA(anciennete);
        System.out.println("IA " + IA);
        // Calcul de IB(i) - Indicateur de dernière année de bénéfice
        double IB = calculerIB(anneeDernierBenefice);
        System.out.println("IB " + IB);

        // Calcul du score selon la formule
        // S(i) = [((3 IA(i)) / (1 + 3 * D(i))) + IB(i)] * (1 + 5% * C(i))

        double numerateur = 3.0 * IA;
        double denominateurInterne = 1.0 + (3.0 * nbBenefice);

        if (denominateurInterne == 0) {
            denominateurInterne = 1.0; // Éviter division par zéro
        }

        double fractionInterne = numerateur / denominateurInterne;

        double scoreSansEnfants = fractionInterne + IB;

        // Facteur enfants : (1 + 5% * C(i))
        double facteurEnfants = 1.0 + (0.05 * nbEnfants);

        double scoreFinal = scoreSansEnfants * facteurEnfants;
        System.out.println("scoreFinal  " + scoreFinal);

        return Math.round(scoreFinal * 100.0) / 100.0; // Arrondir à 2 décimales
    }

    /**
     * NOUVEAU: Calcule le score pour un retraité selon la formule adaptée
     * Utilise l'âge, le nombre de bénéfices et l'année du dernier bénéfice
     * Sans ancienneté ni nombre d'enfants
     */
    private double calculerScoreRetraite(DossierEstivageEte dossier, EstivagePrestation prestation) {
        // Récupérer les variables
        double age = calculerAge(dossier, prestation); // Âge en années
        Integer anneeDernierBenefice = dossier.getAnneeDernierBenefice(); // B(i)
        Integer nbBenefice = dossier.getNbBenefice(); // D(i)

        // Valeurs par défaut si null
        if (anneeDernierBenefice == null) anneeDernierBenefice = 0;
        if (nbBenefice == null) nbBenefice = 0;

        // 1️⃣ Calcul de IA_age(i) - Indicateur d'âge (remplace l'ancienneté)
        System.out.println("IA Age " + age);

        // 2️⃣ Calcul de IB(i) - Indicateur de dernière année de bénéfice (identique)
        double IB = calculerIBRetraite(anneeDernierBenefice);
        System.out.println("IB " + IB);

        // 3️⃣ Calcul du score selon la formule adaptée
        // S_retraite(i) = ((3 * IA_age(i)) / (1 + 3 * D(i))) + IB(i)
        // Sans le facteur enfants (C(i))

        double numerateur = 3.0 * age;
        double denominateurInterne = 1.0 + (3.0 * nbBenefice);

        if (denominateurInterne == 0) {
            denominateurInterne = 1.0; // Éviter division par zéro
        }

        double fractionInterne = numerateur / denominateurInterne;
        double scoreRetraite = fractionInterne + IB;

        System.out.println("Score retraité " + scoreRetraite);

        return Math.round(scoreRetraite * 100.0) / 100.0; // Arrondir à 2 décimales
    }

    /**
     * Calcule IA(i) selon les règles :
     * - Pour A(i) < 4 ans : IA(i) = A(i)/4
     * - Pour 4 ≤ A(i) < 10 ans : IA(i) = (1,5 * A(i)) - 5
     * - Pour A(i) ≥ 10 ans : IA(i) = A(i)
     */
    private double calculerIA(double anciennete) {
        if (anciennete < 4) {
            return anciennete / 4.0;
        } else if (anciennete < 10) {
            return (1.5 * anciennete) - 5;
        } else {
            return anciennete;
        }
    }

    /**
     * Calcule IB(i) selon les règles :
     * - Pour B(i) = 0 ou non servie : IB(i) = 250
     * - Pour B(i) < Annee_en_cours - 7 : IB(i) = 200
     * - Pour B(i) < Annee_en_cours - 6 : IB(i) = 150
     * - Pour B(i) < Annee_en_cours - 5 : IB(i) = 125
     * - Pour B(i) < Annee_en_cours - 4 : IB(i) = 100
     * - Pour B(i) < Annee_en_cours - 3 : IB(i) = 75
     * - Pour B(i) ≥ Annee_en_cours - 3 : IB(i) = 0
     */
    private double calculerIB(Integer anneeDernierBenefice) {
        int anneeEnCours = Year.now().getValue();

        if (anneeDernierBenefice == null || anneeDernierBenefice == 0) {
            return 250.0; // Non servie
        }
        if (anneeDernierBenefice < anneeEnCours - 7) {
            return 200.0;
        } else if (anneeDernierBenefice < anneeEnCours - 6) {
            return 150.0;
        } else if (anneeDernierBenefice < anneeEnCours - 5) {
            return 125.0;
        } else if (anneeDernierBenefice < anneeEnCours - 4) {
            return 100.0;
        } else if (anneeDernierBenefice < anneeEnCours - 3) {
            return 75.0;
        } else {
            return 0.0; // Bénéficié récemment (dernières 3 années)
        }
    }

    /**
     * Détermine si l'adhérent est retraité
     */
    private boolean estRetraite(Integer matricule) {
        Adherent adherent = adherentRepository.findAdherentByMatricule(matricule);
        return (adherent.getPosition().getType().equalsIgnoreCase("ret") || adherent.getPosition().getType().equalsIgnoreCase("dcd"))
                && adherent.getPosition().isDroit();

    }

    private double calculerIBRetraite(Integer anneeDernierBenefice) {
        int anneeEnCours = Year.now().getValue();

        if (anneeDernierBenefice == null || anneeDernierBenefice == 0) {
            return 250.0; // Non servie
        }
        if (anneeDernierBenefice < anneeEnCours - 7) {
            return 200.0;
        } else if (anneeDernierBenefice < anneeEnCours - 6) {
            return 150.0;
        } else if (anneeDernierBenefice < anneeEnCours - 5) {
            return 125.0;
        } else if (anneeDernierBenefice < anneeEnCours - 4) {
            return 100.0;
        } else if (anneeDernierBenefice < anneeEnCours - 3) {
            return 75.0;
        } else if (anneeDernierBenefice < anneeEnCours - 2) {
            return 50.0;
        } else if (anneeDernierBenefice < anneeEnCours - 1) {
            return 25.0;
        } else {
            return 0.0;
        }
    }

}