package com.church.finance.config;

import com.church.finance.entity.User;
import com.church.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Vérifier si un SUPER_ADMIN existe déjà
        if (userRepository.findByUsername("super_admin").isEmpty() &&
            userRepository.findByUsername("admin_sys").isEmpty()) {
            
            log.info("Création du compte SUPER_ADMIN par défaut...");
            
            User superAdmin = new User();
            superAdmin.setUsername("super_admin");
            superAdmin.setFirstName("Super");
            superAdmin.setLastName("Admin");
            superAdmin.setGender("MALE");
            superAdmin.setEmail("super_admin@church.com");
            superAdmin.setPhone("0000000000");
            superAdmin.setPassword(passwordEncoder.encode("admin123"));
            superAdmin.setRole("SUPER_ADMIN");
            
            userRepository.save(superAdmin);
            log.info("Compte SUPER_ADMIN créé avec succès. Nom d'utilisateur: super_admin, Mot de passe: admin123");
        } else {
            log.info("Un compte SUPER_ADMIN existe déjà");
        }
    }
}