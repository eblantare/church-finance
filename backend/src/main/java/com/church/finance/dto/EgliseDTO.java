package com.church.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EgliseDTO {
    private String id;
    private String nom;
    private String telephone;
    private String adresse;
    private String logo;
    private String createdAt;
    private String updatedAt;
}