// src/main/java/com/church/finance/dto/TransactionDTO.java
package com.church.finance.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private String id;
    private double amount;  // Changé de BigDecimal à double
    private LocalDate date;
    private String description;
    private String categoryId;
    private String categoryName;
    private String categoryType;
    private String donorName;
    private Boolean isAnonymous;
    private String createdById;
    private String createdByName;
    private String egliseId;
}
