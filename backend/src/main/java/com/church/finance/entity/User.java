package com.church.finance.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    private String id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(nullable = false)
    private String gender;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String role;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "eglise_id")
    private Eglise eglise;
    
    @Column(name = "phone")
    private String phone;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Méthode utilitaire pour récupérer l'ID de l'église
     * @return l'ID de l'église ou null si l'utilisateur n'a pas d'église
     */
    public String getEgliseId() {
        return eglise != null ? eglise.getId() : null;
    }
    
    /**
     * Méthode utilitaire pour récupérer le nom de l'église
     * @return le nom de l'église ou null si l'utilisateur n'a pas d'église
     */
    public String getEgliseNom() {
        return eglise != null ? eglise.getNom() : null;
    }
}