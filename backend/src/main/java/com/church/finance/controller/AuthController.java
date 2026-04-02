package com.church.finance.controller;

import com.church.finance.dto.ForgotPasswordRequest;
import com.church.finance.dto.LoginRequest;
import com.church.finance.dto.LoginResponse;
import com.church.finance.dto.VerifyResetCodeRequest;
import com.church.finance.entity.User;
import com.church.finance.repository.UserRepository;
import com.church.finance.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    private final Map<String, String> resetCodes = new ConcurrentHashMap<>();
    private final Map<String, Long> resetCodeTimestamps = new ConcurrentHashMap<>();

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        log.info("Tentative de connexion pour: {}", request.getUsername());
        
        User user = userRepository.findByUsername(request.getUsername()).orElse(null);
        
        if (user == null) {
            log.warn("Utilisateur non trouvé: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Nom d'utilisateur incorrect");
        }
        
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.info("Connexion réussie pour: {}", user.getUsername());
            log.info("Utilisateur ID: {}, Église ID: {}, Église Nom: {}, Rôle: {}", 
                user.getId(), user.getEgliseId(), user.getEgliseNom(), user.getRole());
            
            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            response.setRole(user.getRole());
            response.setEgliseId(user.getEgliseId());
            response.setEgliseNom(user.getEgliseNom());
            
            return ResponseEntity.ok(response);
        } else {
            log.warn("Mot de passe incorrect pour: {}", user.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Mot de passe incorrect");
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        log.info("Demande de réinitialisation pour: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        
        if (user == null) {
            log.warn("Email non trouvé: {}", request.getEmail());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Aucun compte trouvé avec cet email");
        }
        
        String resetCode = String.format("%06d", new Random().nextInt(999999));
        
        resetCodes.put(request.getEmail(), resetCode);
        resetCodeTimestamps.put(request.getEmail(), System.currentTimeMillis());
        
        try {
            emailService.sendResetCode(request.getEmail(), resetCode);
            log.info("✅ Email envoyé avec succès à {} - Code: {}", request.getEmail(), resetCode);
        } catch (Exception e) {
            log.error("❌ Erreur envoi email: {}", e.getMessage());
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Un code de réinitialisation a été envoyé à votre email");
        response.put("code", resetCode);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<?> verifyResetCode(@RequestBody VerifyResetCodeRequest request) {
        log.info("Vérification du code pour: {}", request.getEmail());
        
        String storedCode = resetCodes.get(request.getEmail());
        Long timestamp = resetCodeTimestamps.get(request.getEmail());
        
        if (storedCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Aucune demande de réinitialisation trouvée");
        }
        
        if (System.currentTimeMillis() - timestamp > 900000) {
            resetCodes.remove(request.getEmail());
            resetCodeTimestamps.remove(request.getEmail());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Code expiré. Veuillez refaire une demande");
        }
        
        if (!storedCode.equals(request.getCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Code invalide");
        }
        
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Utilisateur non trouvé");
        }
        
        String newPassword = request.getNewPassword();
        
        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins 8 caractères");
        }
        if (!newPassword.matches(".*[A-Z].*")) {
            return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins une lettre majuscule");
        }
        if (!newPassword.matches(".*[0-9].*")) {
            return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins un chiffre");
        }
        if (!newPassword.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins un caractère spécial");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        resetCodes.remove(request.getEmail());
        resetCodeTimestamps.remove(request.getEmail());
        
        log.info("✅ Mot de passe réinitialisé avec succès pour: {}", request.getEmail());
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Mot de passe réinitialisé avec succès");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/test-email")
    public ResponseEntity<?> testEmail() {
        try {
            emailService.sendResetCode("romain.blantare@gmail.com", "123456");
            return ResponseEntity.ok("Email de test envoyé");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
}