// src/main/java/com/church/finance/dto/report/TransactionDTO.java
package com.church.finance.dto.report;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TransactionDTO {
    private String id;
    private LocalDate date;  // IMPORTANT: LocalDate, pas Date
    private String description;
    private String category;
    private String donorName;
    private double amount;
    private String type;  // "Revenu" ou "Dépense"
}