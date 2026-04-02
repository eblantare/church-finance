// src/main/java/com/church/finance/dto/LoginResponse.java
package com.church.finance.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String egliseId;   // Ajout
    private String egliseNom;   // Ajout
    private String token;       // Pour JWT si vous l'utilisez
}