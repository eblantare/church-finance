// src/main/java/com/church/finance/dto/report/AccountBalanceDTO.java
package com.church.finance.dto.report;

import lombok.Data;

@Data
public class AccountBalanceDTO {
    private String category;
    private String type;
    private double total;
}