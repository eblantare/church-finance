package com.church.finance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.church.finance.entity.Category;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, String> {  // Changé Long -> String
    List<Category> findByType(String type);
}