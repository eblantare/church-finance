// src/main/java/com/church/finance/dto/report/MonthlyReportDTO.java
package com.church.finance.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class MonthlyReportDTO {
    private int month;
    private int year;
    private String monthName;
    private double totalIncome;
    private double totalExpense;
    private double balance;
    private List<CategorySummaryDTO> byCategory;
    private List<TransactionDTO> transactions;  // TransactionDTO du package report
}