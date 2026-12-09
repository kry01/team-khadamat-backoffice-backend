package ma.gov.finances.fos.backendprestation.pret.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PretRbacInitializer implements ApplicationRunner {

    private final PretRoleService roleService;

    public PretRbacInitializer(PretRoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            roleService.seedDefaultRbac();
            log.info("Module Prêt : rôles et permissions par défaut initialisés.");
        } catch (Exception e) {
            log.error("Erreur lors de l'initialisation des rôles du module Prêt", e);
        }
    }
}
