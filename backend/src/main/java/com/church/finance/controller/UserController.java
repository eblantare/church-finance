package com.church.finance.controller;

import com.church.finance.dto.CreateUserRequest;
import com.church.finance.dto.UpdateUserRequest;
import com.church.finance.dto.UserDTO;
import com.church.finance.entity.Eglise;
import com.church.finance.entity.User;
import com.church.finance.exception.ResourceNotFoundException;
import com.church.finance.repository.EgliseRepository;
import com.church.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final EgliseRepository egliseRepository;  // NOUVEAU
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        log.info("Récupération de tous les utilisateurs");
        List<UserDTO> users = userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String id) {
        log.info("Récupération de l'utilisateur avec l'id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id: " + id));
        return ResponseEntity.ok(convertToDTO(user));
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body("Ce nom d'utilisateur est déjà utilisé");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Cet email est déjà utilisé");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setGender(request.getGender());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : "USER");
        
        // Associer l'église si fournie et non vide
        if (request.getEgliseId() != null && !request.getEgliseId().trim().isEmpty()) {
            try {
                Eglise eglise = egliseRepository.findById(request.getEgliseId())
                        .orElseThrow(() -> new ResourceNotFoundException("Église non trouvée avec l'id: " + request.getEgliseId()));
                user.setEglise(eglise);
                log.info("Utilisateur {} associé à l'église {}", request.getUsername(), eglise.getNom());
            } catch (ResourceNotFoundException e) {
                return ResponseEntity.badRequest().body("Église non trouvée");
            }
        } else {
            log.info("Utilisateur {} créé sans église", request.getUsername());
            // L'église reste null, ce qui est autorisé
        }

        User savedUser = userRepository.save(user);
        return new ResponseEntity<>(convertToDTO(savedUser), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id: " + id));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                return ResponseEntity
                        .badRequest()
                        .body("Cet email est déjà utilisé par un autre utilisateur");
            }
            user.setEmail(request.getEmail());
        }
        
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        
        // Mettre à jour l'église si fournie
        if (request.getEgliseId() != null) {
            if (request.getEgliseId().isEmpty()) {
                user.setEglise(null);
                log.info("Église retirée pour l'utilisateur {}", user.getUsername());
            } else {
                Eglise eglise = egliseRepository.findById(request.getEgliseId())
                        .orElseThrow(() -> new ResourceNotFoundException("Église non trouvée avec l'id: " + request.getEgliseId()));
                user.setEglise(eglise);
                log.info("Église mise à jour pour l'utilisateur {}: {}", user.getUsername(), eglise.getNom());
            }
        }
        
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            String password = request.getPassword();
            if (password.length() < 8) {
                return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins 8 caractères");
            }
            if (!password.matches(".*[A-Z].*")) {
                return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins une lettre majuscule");
            }
            if (!password.matches(".*[0-9].*")) {
                return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins un chiffre");
            }
            if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
                return ResponseEntity.badRequest().body("Le mot de passe doit contenir au moins un caractère spécial");
            }
            user.setPassword(passwordEncoder.encode(password));
        }
        if (request.getRole() != null) user.setRole(request.getRole());

        User updatedUser = userRepository.save(user);
        return ResponseEntity.ok(convertToDTO(updatedUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Utilisateur non trouvé avec l'id: " + id);
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok().body("Utilisateur supprimé avec succès");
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
        dto.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        dto.setUpdatedAt(user.getUpdatedAt() != null ? user.getUpdatedAt().toString() : null);
        return dto;
    }
}