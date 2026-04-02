package com.church.finance.dto;

import lombok.Data;

@Data
public class UserDTO {
    private String id;
    private String username;
    private String firstName;
    private String lastName;
    private String gender;
    private String email;
    private String phone;
    private String role;
    private String egliseId;      // NOUVEAU - peut être null
    private String egliseNom;      // NOUVEAU - peut être null
    private String createdAt;
    private String updatedAt;
}