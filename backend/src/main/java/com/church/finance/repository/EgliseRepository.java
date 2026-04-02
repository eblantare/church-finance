package com.church.finance.repository;

import com.church.finance.entity.Eglise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EgliseRepository extends JpaRepository<Eglise, String> {
    Optional<Eglise> findByNom(String nom);
    boolean existsByNom(String nom);
}
