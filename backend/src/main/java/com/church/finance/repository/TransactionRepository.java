package com.church.finance.repository;

import com.church.finance.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    
    // Trouver les transactions par date
    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Trouver les transactions par date et église
    @Query("SELECT t FROM Transaction t WHERE " +
           "(:egliseId IS NULL OR t.eglise.id = :egliseId) AND " +
           "t.date BETWEEN :startDate AND :endDate")
    List<Transaction> findByDateBetweenAndEgliseId(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate,
                                                    @Param("egliseId") String egliseId);
    
    // Trouver toutes les transactions d'une église
    @Query("SELECT t FROM Transaction t WHERE t.eglise.id = :egliseId")
    List<Transaction> findAllByEgliseId(@Param("egliseId") String egliseId);
    
    // Somme par type et période
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE " +
           "t.category.type = :type AND t.date BETWEEN :start AND :end AND " +
           "(:egliseId IS NULL OR t.eglise.id = :egliseId)")
    BigDecimal sumByCategoryTypeAndDateRange(@Param("type") String type, 
                                             @Param("start") LocalDate start, 
                                             @Param("end") LocalDate end,
                                             @Param("egliseId") String egliseId);
    
    // Résumé par catégorie
    @Query("SELECT t.category.name, COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.date BETWEEN :start AND :end AND " +
           "(:egliseId IS NULL OR t.eglise.id = :egliseId) " +
           "GROUP BY t.category.name")
    List<Object[]> getSummaryByCategory(@Param("start") LocalDate start, 
                                        @Param("end") LocalDate end,
                                        @Param("egliseId") String egliseId);

    List<Transaction> findByEgliseId(String egliseId);
}