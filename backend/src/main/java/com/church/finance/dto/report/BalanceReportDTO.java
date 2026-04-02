// src/main/java/com/church/finance/dto/report/BalanceReportDTO.java
package com.church.finance.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class BalanceReportDTO {
    private List<AccountBalanceDTO> accounts;
    private double totalRevenus;
    private double totalDepenses;
    private double soldeGeneral;
}