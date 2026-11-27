package ma.gov.finances.fos.backendprestation.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import ma.gov.finances.fos.backendprestation.model.CentreEstivage;
import ma.gov.finances.fos.backendprestation.model.ChoixEstivageEte;
import ma.gov.finances.fos.backendprestation.model.DossierEstivageEte;
import ma.gov.finances.fos.backendprestation.model.Facture;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;

import org.thymeleaf.context.Context;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${fromusermail}")
    private String fromUserMail;

    @Value("${fromuser}")
    private String fromUser;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendDossierCreationConfirmation(String toEmail, String toName,
                                                String numeroDossier,
                                                DossierEstivageEte dossier) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromUserMail, fromUser);
            helper.setTo(toEmail);
            helper.setSubject("Confirmation de création de dossier - " + numeroDossier);

            // Préparation du contexte
            Context context = new Context();
            context.setVariable("nom", toName);
            context.setVariable("numeroDossier", numeroDossier);
            context.setVariable("dateCreation", dossier.getDateCreation());
            context.setVariable("statut", dossier.getDernierStatut());

            // Récupérer la liste des choix (à adapter selon votre structure)
            List<ChoixEstivageEte> choixList = getChoixListFromDossier(dossier);
            context.setVariable("choixList", choixList);

            // Afficher ou non la colonne statut selon le statut du dossier
            boolean afficherStatut = dossier.getDernierStatut() != null &&
                    (dossier.getDernierStatut().equals("SELECTIONNE") ||
                            dossier.getDernierStatut().equals("VISE") ||
                            dossier.getDernierStatut().equals("VIRE") ||
                            dossier.getDernierStatut().equals("PAYE"));
            context.setVariable("afficherStatut", afficherStatut);

            // Génération du contenu HTML
            String htmlContent = templateEngine.process("email/dossier-creation-confirmation", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email envoyé à {} pour le dossier {}", toEmail, numeroDossier);

        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("Erreur lors de l'envoi de l'email: {}", e.getMessage());
            throw new RuntimeException("Impossible d'envoyer l'email", e);
        }
    }

    private List<ChoixEstivageEte> getChoixListFromDossier(DossierEstivageEte dossier) {
        // Logique pour récupérer les choix du dossier
        // À adapter selon votre modèle de données
        List<ChoixEstivageEte> choixList = new ArrayList<>();

        // Exemple de conversion
        if (dossier.getChoix() != null) {
            for (ChoixEstivageEte entity : dossier.getChoix()) {
                ChoixEstivageEte choix = new ChoixEstivageEte();
                choix.setNumeroPriorite(entity.getNumeroPriorite());
                choix.setStatut(entity.getStatut());

                // Gérer le centre
                if (entity.getCentre() != null) {
                    CentreEstivage centre = new CentreEstivage();
                    centre.setNom(entity.getCentre().getNom());
                    centre.setVille(entity.getCentre().getVille());
                    centre.setTypeLogement(entity.getCentre().getTypeLogement());
                    choix.setCentre(centre);
                }

                // Gérer la facture
                if (entity.getFacture() != null) {
                    Facture facture = new Facture();
                    facture.setTypeFacture(entity.getFacture().getTypeFacture());
                    facture.setMontant(entity.getFacture().getMontant());
                    choix.setFacture(facture);
                }

                choixList.add(choix);
            }
        }

        return choixList;
    }
}