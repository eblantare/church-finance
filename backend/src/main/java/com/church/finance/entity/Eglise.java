package com.church.finance.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "eglises")
@Data
public class Eglise {
    
    @Id
    private String id;
    
    @Column(nullable = false, length = 200)
    private String nom;
    
    @Column(length = 20)
    private String telephone;
    
    @Column(columnDefinition = "TEXT")
    private String adresse;
    
    @Column(columnDefinition = "TEXT")  // Changé : TEXT au lieu de length=500
    private String logo;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}