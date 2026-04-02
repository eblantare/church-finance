// src/main/java/com/church/finance/controller/ReportController.java
package com.church.finance.controller;

import com.church.finance.dto.report.*;
import com.church.finance.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;

    /**
     * Rapport mensuel
     */
    @GetMapping("/monthly")
    public ResponseEntity<MonthlyReportDTO> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false) String egliseId) {
        log.info("Génération rapport mensuel - mois: {}, année: {}, église: {}", month, year, egliseId);
        MonthlyReportDTO report = reportService.getMonthlyReport(month, year, egliseId);
        return ResponseEntity.ok(report);
    }

    /**
     * Rapport annuel
     */
    @GetMapping("/annual")
    public ResponseEntity<AnnualReportDTO> getAnnualReport(
            @RequestParam int year,
            @RequestParam(required = false) String egliseId) {
        log.info("Génération rapport annuel - année: {}, église: {}", year, egliseId);
        AnnualReportDTO report = reportService.getAnnualReport(year, egliseId);
        return ResponseEntity.ok(report);
    }

    /**
     * Journal des transactions
     */
    @GetMapping("/journal")
    public ResponseEntity<List<TransactionDTO>> getJournal(
            @RequestParam(required = false) String egliseId) {
        log.info("Génération journal - église: {}", egliseId);
        List<TransactionDTO> journal = reportService.getJournal(egliseId);
        return ResponseEntity.ok(journal);
    }

    /**
     * Balance générale
     */
    @GetMapping("/balance")
    public ResponseEntity<BalanceReportDTO> getBalance(
            @RequestParam(required = false) String egliseId) {
        log.info("Génération balance générale - église: {}", egliseId);
        BalanceReportDTO balance = reportService.getBalance(egliseId);
        return ResponseEntity.ok(balance);
    }

    /**
     * Grand livre
     */
    @GetMapping("/ledger")
    public ResponseEntity<List<LedgerEntryDTO>> getLedger(
            @RequestParam(required = false) String egliseId) {
        log.info("Génération grand livre - église: {}", egliseId);
        List<LedgerEntryDTO> ledger = reportService.getLedger(egliseId);
        return ResponseEntity.ok(ledger);
    }

    /**
     * Résumé financier (dashboard)
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getFinancialSummary(
            @RequestParam(required = false) String egliseId) {
        log.info("Génération résumé financier - église: {}", egliseId);
        return ResponseEntity.ok(reportService.getFinancialSummary(egliseId));
    }
}
