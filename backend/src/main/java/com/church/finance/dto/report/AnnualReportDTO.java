// src/main/java/com/church/finance/dto/report/AnnualReportDTO.java
package com.church.finance.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class AnnualReportDTO {
    private int year;
    private List<MonthlySummaryDTO> monthlyData;
    private double totalIncome;
    private double totalExpense;
    private double balance;
}
