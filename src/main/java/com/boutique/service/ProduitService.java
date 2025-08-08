package com.boutique.service;

import com.boutique.dto.ProduitDto;
import com.boutique.entity.Produit;
import com.boutique.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProduitService {
    
    private final ProduitRepository produitRepository;
    
    public List<Produit> getAllProduits() {
        log.debug("Récupération de tous les produits");
        return produitRepository.findAll();
    }
    
    public Page<Produit> getAllProduits(Pageable pageable) {
        log.debug("Récupération des produits avec pagination: {}", pageable);
        return produitRepository.findAll(pageable);
    }
    
    public Optional<Produit> getProduitById(Long id) {
        log.debug("Récupération du produit avec l'ID: {}", id);
        return produitRepository.findById(id);
    }
    
    public Produit createProduit(ProduitDto produitDto) {
        log.debug("Création d'un nouveau produit: {}", produitDto);
        Produit produit = new Produit();
        produit.setNom(produitDto.getNom());
        produit.setDescription(produitDto.getDescription());
        produit.setPrixUnitaire(produitDto.getPrixUnitaire());
        
        Produit savedProduit = produitRepository.save(produit);
        log.info("Produit créé avec succès avec l'ID: {}", savedProduit.getId());
        return savedProduit;
    }
    
    public Optional<Produit> updateProduit(Long id, ProduitDto produitDto) {
        log.debug("Mise à jour du produit avec l'ID: {}", id);
        return produitRepository.findById(id)
                .map(produit -> {
                    produit.setNom(produitDto.getNom());
                    produit.setDescription(produitDto.getDescription());
                    produit.setPrixUnitaire(produitDto.getPrixUnitaire());
                    Produit updatedProduit = produitRepository.save(produit);
                    log.info("Produit mis à jour avec succès: {}", updatedProduit.getId());
                    return updatedProduit;
                });
    }
    
    public boolean deleteProduit(Long id) {
        log.debug("Suppression du produit avec l'ID: {}", id);
        if (produitRepository.existsById(id)) {
            produitRepository.deleteById(id);
            log.info("Produit supprimé avec succès: {}", id);
            return true;
        }
        log.warn("Tentative de suppression d'un produit inexistant: {}", id);
        return false;
    }
    
    public List<Produit> searchProduits(String keyword) {
        log.debug("Recherche de produits avec le mot-clé: {}", keyword);
        return produitRepository.findByNomContainingIgnoreCase(keyword);
    }
}