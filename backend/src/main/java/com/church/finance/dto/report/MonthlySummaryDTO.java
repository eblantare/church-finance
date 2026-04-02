// src/main/java/com/church/finance/dto/report/MonthlySummaryDTO.java
package com.church.finance.dto.report;

import lombok.Data;

@Data
public class MonthlySummaryDTO {
    private int month;
    private String monthName;
    private double totalIncome;
    private double totalExpense;
    private double balance;
}