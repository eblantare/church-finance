// src/main/java/com/church/finance/dto/report/LedgerEntryDTO.java
package com.church.finance.dto.report;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LedgerEntryDTO {
    private LocalDate date;  // IMPORTANT: LocalDate, pas Date
    private String description;
    private String category;
    private double debit;
    private double credit;
    private double solde;
}