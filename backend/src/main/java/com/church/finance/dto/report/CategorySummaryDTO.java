// src/main/java/com/church/finance/dto/report/CategorySummaryDTO.java
package com.church.finance.dto.report;

import lombok.Data;

@Data
public class CategorySummaryDTO {
    private String category;
    private double totalIncome;
    private double totalExpense;
}