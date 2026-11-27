package ma.gov.finances.fos.backendprestation.service;

import ma.gov.finances.fos.backendprestation.model.Gestionnaire;
import ma.gov.finances.fos.backendprestation.repository.GestionnaireRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class MigrationService {

    private static final Logger logger = LoggerFactory.getLogger(MigrationService.class);

    private final GestionnaireRepository gestionnaireRepository;
    private final PasswordEncoder passwordEncoder;

    public MigrationService(GestionnaireRepository gestionnaireRepository,
                            PasswordEncoder passwordEncoder) {
        this.gestionnaireRepository = gestionnaireRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void migrerMotsDePasseExistants() {
        int migres = 0;
        for (Gestionnaire g : gestionnaireRepository.findAll()) {
            String pwd = g.getPassword();
            if (pwd == null || pwd.isBlank()) {
                logger.warn("Mot de passe vide pour {}, à réinitialiser manuellement", g.getUsername());
                continue;
            }
            if (estDejaHashe(pwd)) continue;
            g.setPassword(passwordEncoder.encode(pwd));
            gestionnaireRepository.save(g);
            migres++;
        }
        logger.info("Migration terminée : {} mot(s) de passe migré(s)", migres);
    }

    /**
     * Vérifie si un mot de passe est déjà hashé avec BCrypt
     * Un hash BCrypt commence toujours par $2a$, $2b$ ou $2y$
     */
    private boolean estDejaHashe(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }

        // Vérification du format BCrypt
        return password.matches("^\\$2[aby]\\$.*$") && password.length() == 60;
    }
}