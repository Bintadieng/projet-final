package com.boutique.controller;

import com.boutique.dto.ProduitDto;
import com.boutique.entity.Produit;
import com.boutique.service.ProduitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Produits", description = "Gestion des produits")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProduitController {
    
    private final ProduitService produitService;
    
    @GetMapping
    @Operation(summary = "Lister tous les produits", description = "Récupère la liste de tous les produits avec pagination optionnelle")
    public ResponseEntity<Page<Produit>> getAllProduits(
            @Parameter(description = "Numéro de page (commence à 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Champ de tri")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Direction du tri (asc ou desc)")
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : 
            Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Produit> produits = produitService.getAllProduits(pageable);
        
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un produit par ID", description = "Récupère un produit spécifique par son identifiant")
    public ResponseEntity<Produit> getProduitById(
            @Parameter(description = "ID du produit", required = true)
            @PathVariable Long id) {
        
        return produitService.getProduitById(id)
                .map(produit -> ResponseEntity.ok(produit))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    @Operation(summary = "Créer un nouveau produit", description = "Crée un nouveau produit (accessible aux CLIENT et MANAGER)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('CLIENT') or hasRole('MANAGER')")
    public ResponseEntity<Produit> createProduit(@Valid @RequestBody ProduitDto produitDto) {
        log.info("Création d'un nouveau produit: {}", produitDto.getNom());
        Produit nouveauProduit = produitService.createProduit(produitDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouveauProduit);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit", description = "Modifie un produit existant (accessible aux MANAGER uniquement)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Produit> updateProduit(
            @Parameter(description = "ID du produit", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ProduitDto produitDto) {
        
        log.info("Modification du produit avec l'ID: {}", id);
        return produitService.updateProduit(id, produitDto)
                .map(produit -> ResponseEntity.ok(produit))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un produit", description = "Supprime un produit (accessible aux MANAGER uniquement)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteProduit(
            @Parameter(description = "ID du produit", required = true)
            @PathVariable Long id) {
        
        log.info("Suppression du produit avec l'ID: {}", id);
        if (produitService.deleteProduit(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/search")
    @Operation(summary = "Rechercher des produits", description = "Recherche des produits par nom")
    public ResponseEntity<List<Produit>> searchProduits(
            @Parameter(description = "Mot-clé de recherche", required = true)
            @RequestParam String keyword) {
        
        List<Produit> produits = produitService.searchProduits(keyword);
        return ResponseEntity.ok(produits);
    }
}