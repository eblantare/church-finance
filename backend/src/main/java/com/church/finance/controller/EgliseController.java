package com.church.finance.controller;

import com.church.finance.dto.EgliseDTO;
import com.church.finance.entity.Eglise;
import com.church.finance.repository.EgliseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/eglises")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class EgliseController {

    private final EgliseRepository egliseRepository;
    private final String uploadPath = "uploads";

    @GetMapping
    public ResponseEntity<List<EgliseDTO>> getAll() {
        List<EgliseDTO> list = egliseRepository.findAll().stream()
                .map(e -> new EgliseDTO(
                    e.getId(), 
                    e.getNom(), 
                    e.getTelephone(), 
                    e.getAdresse(), 
                    e.getLogo(),
                    e.getCreatedAt() != null ? e.getCreatedAt().toString() : null,
                    e.getUpdatedAt() != null ? e.getUpdatedAt().toString() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<EgliseDTO> create(@RequestBody EgliseDTO dto) {
        System.out.println("CREATE - Création d'une nouvelle église");
        
        Eglise eglise = new Eglise();
        eglise.setId(UUID.randomUUID().toString());
        eglise.setNom(dto.getNom());
        eglise.setTelephone(dto.getTelephone());
        eglise.setAdresse(dto.getAdresse());
        eglise.setLogo(dto.getLogo());
        eglise.setCreatedAt(LocalDateTime.now());
        eglise.setUpdatedAt(LocalDateTime.now());
        
        Eglise saved = egliseRepository.save(eglise);
        System.out.println("CREATE - Église créée avec ID: " + saved.getId());
        
        return ResponseEntity.ok(new EgliseDTO(
            saved.getId(), 
            saved.getNom(), 
            saved.getTelephone(), 
            saved.getAdresse(), 
            saved.getLogo(),
            saved.getCreatedAt().toString(),
            saved.getUpdatedAt().toString()
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EgliseDTO> update(@PathVariable String id, @RequestBody EgliseDTO dto) {
        System.out.println("UPDATE - Mise à jour de l'église ID: " + id);
        
        Eglise eglise = egliseRepository.findById(id).orElse(null);
        if (eglise == null) {
            System.out.println("UPDATE - Église non trouvée");
            return ResponseEntity.notFound().build();
        }
        
        eglise.setNom(dto.getNom());
        eglise.setTelephone(dto.getTelephone());
        eglise.setAdresse(dto.getAdresse());
        eglise.setLogo(dto.getLogo());
        eglise.setUpdatedAt(LocalDateTime.now());
        
        Eglise saved = egliseRepository.save(eglise);
        System.out.println("UPDATE - Église mise à jour");
        
        return ResponseEntity.ok(new EgliseDTO(
            saved.getId(), 
            saved.getNom(), 
            saved.getTelephone(), 
            saved.getAdresse(), 
            saved.getLogo(),
            saved.getCreatedAt().toString(),
            saved.getUpdatedAt().toString()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        egliseRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadLogo(@RequestParam("file") MultipartFile file) {
        try {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = uploadDir.resolve(filename);
            Files.write(filePath, file.getBytes());
            
            String url = "/uploads/" + filename;
            System.out.println("Upload réussi: " + url);
            return ResponseEntity.ok(url);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erreur upload");
        }
    }
}