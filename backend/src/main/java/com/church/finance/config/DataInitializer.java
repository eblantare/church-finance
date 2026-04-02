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
        // Vérifier si l'admin existe déjà
        if (!userRepository.findByUsername("admin_sys").isPresent()) {
            log.info("Création de l'utilisateur admin par défaut...");
            
            User admin = new User();
            admin.setUsername("admin_sys");
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setGender("MALE");
            admin.setEmail("admin@church.com");
            admin.setPhone("+22890000000");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole("ADMIN");
            
            userRepository.save(admin);
            log.info("Admin créé avec succès - username: admin_sys, password: Admin@123");
        } else {
            log.info("L'utilisateur admin existe déjà, création ignorée");
        }
    }
}