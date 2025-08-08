package com.boutique.repository;

import com.boutique.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    
    List<Produit> findByNomContainingIgnoreCase(String nom);
    
    List<Produit> findByPrixUnitaireBetween(BigDecimal prixMin, BigDecimal prixMax);
    
    @Query("SELECT p FROM Produit p WHERE p.nom LIKE %:keyword% OR p.description LIKE %:keyword%")
    Page<Produit> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
}