package com.church.finance.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEgliseRequest {
    private String nom;
    private String telephone;
    private String adresse;
    private String logo;
}