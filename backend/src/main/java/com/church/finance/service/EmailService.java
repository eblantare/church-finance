package com.church.finance.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendResetCode(String to, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Réinitialisation de votre mot de passe - SY.GE.FY");
            message.setText(
                "Bonjour,\n\n" +
                "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
                "Votre code de réinitialisation est : " + code + "\n\n" +
                "Ce code est valable pendant 15 minutes.\n\n" +
                "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
                "Cordialement,\n" +
                "L'équipe SY.GE.FY"
            );
            message.setFrom("romain.blantare@gmail.com");
            
            log.info("Tentative d'envoi d'email à: {}", to);
            mailSender.send(message);
            log.info("✅ Email envoyé avec succès à {} - Code: {}", to, code);
            
        } catch (Exception e) {
            log.error("❌ Erreur envoi email à {}: {}", to, e.getMessage());
            log.error("Détails de l'erreur: ", e);
            // Ne pas lancer d'exception, pour que le code soit toujours retourné
        }
    }
}