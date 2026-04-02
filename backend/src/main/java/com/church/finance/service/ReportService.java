// src/main/java/com/church/finance/service/ReportService.java
package com.church.finance.service;

import com.church.finance.dto.report.*;
import com.church.finance.entity.Transaction;
import com.church.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final TransactionRepository transactionRepository;
    
    private static final String[] MONTH_NAMES = {
        "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    };

    public MonthlyReportDTO getMonthlyReport(int month, int year, String egliseId) {
        log.info("Calcul du rapport mensuel pour {}/{} - église: {}", month, year, egliseId);
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = YearMonth.of(year, month).atEndOfMonth();
        
        List<Transaction> transactions = transactionRepository.findByDateBetweenAndEgliseId(startDate, endDate, egliseId);
        
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) < 0)
                .map(t -> t.getAmount().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal balance = totalIncome.subtract(totalExpense);
        
        Map<String, CategorySummaryDTO> categoryMap = new HashMap<>();
        for (Transaction t : transactions) {
            String catName = t.getCategory() != null ? t.getCategory().getName() : "Non catégorisé";
            CategorySummaryDTO cat = categoryMap.computeIfAbsent(catName, k -> {
                CategorySummaryDTO dto = new CategorySummaryDTO();
                dto.setCategory(catName);
                return dto;
            });
            
            if (t.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                cat.setTotalIncome(cat.getTotalIncome() + t.getAmount().doubleValue());
            } else {
                cat.setTotalExpense(cat.getTotalExpense() + t.getAmount().abs().doubleValue());
            }
        }
        
        MonthlyReportDTO report = new MonthlyReportDTO();
        report.setMonth(month);
        report.setYear(year);
        report.setMonthName(MONTH_NAMES[month - 1]);
        report.setTotalIncome(totalIncome.doubleValue());
        report.setTotalExpense(totalExpense.doubleValue());
        report.setBalance(balance.doubleValue());
        report.setByCategory(new ArrayList<>(categoryMap.values()));
        report.setTransactions(transactions.stream()
                .map(this::toTransactionDTO)
                .collect(Collectors.toList()));
        
        return report;
    }

    public AnnualReportDTO getAnnualReport(int year, String egliseId) {
        log.info("Calcul du rapport annuel pour {} - église: {}", year, egliseId);
        
        List<MonthlySummaryDTO> monthlyData = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        
        for (int month = 1; month <= 12; month++) {
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = YearMonth.of(year, month).atEndOfMonth();
            
            List<Transaction> transactions = transactionRepository.findByDateBetweenAndEgliseId(startDate, endDate, egliseId);
            
            BigDecimal monthIncome = transactions.stream()
                    .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) > 0)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal monthExpense = transactions.stream()
                    .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) < 0)
                    .map(t -> t.getAmount().abs())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            totalIncome = totalIncome.add(monthIncome);
            totalExpense = totalExpense.add(monthExpense);
            
            MonthlySummaryDTO monthDto = new MonthlySummaryDTO();
            monthDto.setMonth(month);
            monthDto.setMonthName(MONTH_NAMES[month - 1]);
            monthDto.setTotalIncome(monthIncome.doubleValue());
            monthDto.setTotalExpense(monthExpense.doubleValue());
            monthDto.setBalance(monthIncome.subtract(monthExpense).doubleValue());
            
            monthlyData.add(monthDto);
        }
        
        AnnualReportDTO report = new AnnualReportDTO();
        report.setYear(year);
        report.setMonthlyData(monthlyData);
        report.setTotalIncome(totalIncome.doubleValue());
        report.setTotalExpense(totalExpense.doubleValue());
        report.setBalance(totalIncome.subtract(totalExpense).doubleValue());
        
        return report;
    }

    public List<TransactionDTO> getJournal(String egliseId) {
        List<Transaction> transactions = transactionRepository.findAllByEgliseId(egliseId);
        
        return transactions.stream()
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .map(this::toTransactionDTO)
                .collect(Collectors.toList());
    }

    public BalanceReportDTO getBalance(String egliseId) {
        List<Transaction> transactions = transactionRepository.findAllByEgliseId(egliseId);
        
        Map<String, AccountBalanceDTO> accountMap = new HashMap<>();
        
        for (Transaction t : transactions) {
            String catName = t.getCategory() != null ? t.getCategory().getName() : "Non catégorisé";
            String type = t.getAmount().compareTo(BigDecimal.ZERO) > 0 ? "Revenu" : "Dépense";
            
            AccountBalanceDTO account = accountMap.computeIfAbsent(catName, k -> {
                AccountBalanceDTO dto = new AccountBalanceDTO();
                dto.setCategory(catName);
                dto.setType(type);
                return dto;
            });
            
            account.setTotal(account.getTotal() + t.getAmount().abs().doubleValue());
        }
        
        double totalRevenus = accountMap.values().stream()
                .filter(a -> "Revenu".equals(a.getType()))
                .mapToDouble(AccountBalanceDTO::getTotal)
                .sum();
        
        double totalDepenses = accountMap.values().stream()
                .filter(a -> "Dépense".equals(a.getType()))
                .mapToDouble(AccountBalanceDTO::getTotal)
                .sum();
        
        BalanceReportDTO report = new BalanceReportDTO();
        report.setAccounts(new ArrayList<>(accountMap.values()));
        report.setTotalRevenus(totalRevenus);
        report.setTotalDepenses(totalDepenses);
        report.setSoldeGeneral(totalRevenus - totalDepenses);
        
        return report;
    }

    public List<LedgerEntryDTO> getLedger(String egliseId) {
        List<Transaction> transactions = transactionRepository.findAllByEgliseId(egliseId);
        
        List<LedgerEntryDTO> entries = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;
        
        for (Transaction t : transactions.stream()
                .sorted(Comparator.comparing(Transaction::getDate))
                .toList()) {
            
            LedgerEntryDTO entry = new LedgerEntryDTO();
            entry.setDate(t.getDate());
            entry.setDescription(t.getDescription());
            entry.setCategory(t.getCategory() != null ? t.getCategory().getName() : "Non catégorisé");
            
            if (t.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                entry.setDebit(t.getAmount().abs().doubleValue());
                runningBalance = runningBalance.subtract(t.getAmount().abs());
            } else {
                entry.setCredit(t.getAmount().doubleValue());
                runningBalance = runningBalance.add(t.getAmount());
            }
            
            entry.setSolde(runningBalance.doubleValue());
            entries.add(entry);
        }
        
        return entries;
    }

    public Map<String, Object> getFinancialSummary(String egliseId) {
        List<Transaction> transactions = transactionRepository.findAllByEgliseId(egliseId);
        
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) < 0)
                .map(t -> t.getAmount().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal balance = totalIncome.subtract(totalExpense);
        
        List<TransactionDTO> recentTransactions = transactions.stream()
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .limit(10)
                .map(this::toTransactionDTO)
                .collect(Collectors.toList());
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalIncome", totalIncome.doubleValue());
        summary.put("totalExpense", totalExpense.doubleValue());
        summary.put("balance", balance.doubleValue());
        summary.put("recentTransactions", recentTransactions);
        
        return summary;
    }

    private TransactionDTO toTransactionDTO(Transaction t) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(t.getId());
        dto.setDate(t.getDate());
        dto.setDescription(t.getDescription());
        dto.setCategory(t.getCategory() != null ? t.getCategory().getName() : "Non catégorisé");
        dto.setDonorName(t.getDonorName());
        dto.setAmount(t.getAmount().doubleValue());
        dto.setType(t.getAmount().compareTo(BigDecimal.ZERO) > 0 ? "Revenu" : "Dépense");
        return dto;
    }
}