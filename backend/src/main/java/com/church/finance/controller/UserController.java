package com.church.finance.controller;

import com.church.finance.dto.UserDTO;
import com.church.finance.entity.User;
import com.church.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers(
            @RequestParam(required = false) String egliseId) {
        
        log.info("🔵 GET /api/users - egliseId reçu: {}", egliseId);
        
        List<User> users;
        
        if (egliseId != null && !egliseId.isEmpty()) {
            // Filtrer par église
            users = userRepository.findAll().stream()
                    .filter(u -> u.getEglise() != null && egliseId.equals(u.getEglise().getId()))
                    .collect(Collectors.toList());
            log.info("🔵 Filtré par église {}: {} utilisateurs", egliseId, users.size());
        } else {
            users = userRepository.findAll();
            log.info("🔵 Tous les utilisateurs: {}", users.size());
        }
        
        List<UserDTO> result = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setGender(user.getGender());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        if (user.getEglise() != null) {
            dto.setEgliseId(user.getEglise().getId());
            dto.setEgliseNom(user.getEglise().getNom());
        }
        return dto;
    }
}