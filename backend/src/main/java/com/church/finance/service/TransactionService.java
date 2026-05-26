// src/main/java/com/church/finance/service/TransactionService.java
package com.church.finance.service;

import com.church.finance.dto.TransactionDTO;
import com.church.finance.entity.Transaction;
import com.church.finance.entity.Category;
import com.church.finance.entity.Eglise;
import com.church.finance.exception.ResourceNotFoundException;
import com.church.finance.repository.TransactionRepository;
import com.church.finance.repository.CategoryRepository;
import com.church.finance.repository.EgliseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final EgliseRepository egliseRepository;  // ✅ AJOUTEZ CETTE LIGNE
    
    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public TransactionDTO getTransactionById(String id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction non trouvée avec l'id: " + id));
        return convertToDTO(transaction);
    }
    
    @Transactional
    public TransactionDTO createTransaction(TransactionDTO dto) {
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.valueOf(dto.getAmount()));
        transaction.setDate(dto.getDate());
        transaction.setDescription(dto.getDescription());
        
        transaction.setDonorName(dto.getDonorName());
        transaction.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : false);
        
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie non trouvée avec l'id: " + dto.getCategoryId()));
        transaction.setCategory(category);
        
        // ✅ AJOUTEZ CES LIGNES - Sauvegarder l'église
        if (dto.getEgliseId() != null && !dto.getEgliseId().isEmpty()) {
            Eglise eglise = egliseRepository.findById(dto.getEgliseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Église non trouvée avec l'id: " + dto.getEgliseId()));
            transaction.setEglise(eglise);
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction);
    }
    
    @Transactional
    public TransactionDTO updateTransaction(String id, TransactionDTO dto) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction non trouvée avec l'id: " + id));
        
        transaction.setAmount(BigDecimal.valueOf(dto.getAmount()));
        transaction.setDate(dto.getDate());
        transaction.setDescription(dto.getDescription());
        
        transaction.setDonorName(dto.getDonorName());
        transaction.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : false);
        
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Catégorie non trouvée avec l'id: " + dto.getCategoryId()));
            transaction.setCategory(category);
        }
        
        // ✅ AJOUTEZ CES LIGNES - Mettre à jour l'église
        if (dto.getEgliseId() != null && !dto.getEgliseId().isEmpty()) {
            Eglise eglise = egliseRepository.findById(dto.getEgliseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Église non trouvée avec l'id: " + dto.getEgliseId()));
            transaction.setEglise(eglise);
        }
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return convertToDTO(updatedTransaction);
    }
    
    @Transactional
    public void deleteTransaction(String id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction non trouvée avec l'id: " + id);
        }
        transactionRepository.deleteById(id);
    }
    
    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setAmount(transaction.getAmount().doubleValue());
        dto.setDate(transaction.getDate());
        dto.setDescription(transaction.getDescription());
        
        dto.setDonorName(transaction.getDonorName());
        dto.setIsAnonymous(transaction.getIsAnonymous());
        
        if (transaction.getCategory() != null) {
            dto.setCategoryId(transaction.getCategory().getId());
            dto.setCategoryName(transaction.getCategory().getName());
            dto.setCategoryType(transaction.getCategory().getType());
        }
        
        // ✅ AJOUTEZ CES LIGNES - Récupérer l'ID de l'église
        if (transaction.getEglise() != null) {
            dto.setEgliseId(transaction.getEglise().getId());
        }
        
        return dto;
    }

    public List<TransactionDTO> getTransactionsByEgliseId(String egliseId) {
        return transactionRepository.findByEgliseId(egliseId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}