package com.boutique.service;

import com.boutique.dto.ProduitDto;
import com.boutique.entity.Produit;
import com.boutique.repository.ProduitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {
    
    @Mock
    private ProduitRepository produitRepository;
    
    @InjectMocks
    private ProduitService produitService;
    
    private Produit produit;
    private ProduitDto produitDto;
    
    @BeforeEach
    void setUp() {
        produit = new Produit(1L, "Test Produit", "Description test", new BigDecimal("99.99"));
        produitDto = new ProduitDto(null, "Test Produit", "Description test", new BigDecimal("99.99"));
    }
    
    @Test
    void getAllProduits_ShouldReturnAllProduits() {
        // Given
        List<Produit> produits = Arrays.asList(produit);
        when(produitRepository.findAll()).thenReturn(produits);
        
        // When
        List<Produit> result = produitService.getAllProduits();
        
        // Then
        assertEquals(1, result.size());
        assertEquals("Test Produit", result.get(0).getNom());
        verify(produitRepository).findAll();
    }
    
    @Test
    void getAllProduitsWithPagination_ShouldReturnPageOfProduits() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Produit> page = new PageImpl<>(Arrays.asList(produit));
        when(produitRepository.findAll(pageable)).thenReturn(page);
        
        // When
        Page<Produit> result = produitService.getAllProduits(pageable);
        
        // Then
        assertEquals(1, result.getContent().size());
        assertEquals("Test Produit", result.getContent().get(0).getNom());
        verify(produitRepository).findAll(pageable);
    }
    
    @Test
    void getProduitById_WhenExists_ShouldReturnProduit() {
        // Given
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        
        // When
        Optional<Produit> result = produitService.getProduitById(1L);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals("Test Produit", result.get().getNom());
        verify(produitRepository).findById(1L);
    }
    
    @Test
    void getProduitById_WhenNotExists_ShouldReturnEmpty() {
        // Given
        when(produitRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When
        Optional<Produit> result = produitService.getProduitById(1L);
        
        // Then
        assertFalse(result.isPresent());
        verify(produitRepository).findById(1L);
    }
    
    @Test
    void createProduit_ShouldCreateAndReturnProduit() {
        // Given
        when(produitRepository.save(any(Produit.class))).thenReturn(produit);
        
        // When
        Produit result = produitService.createProduit(produitDto);
        
        // Then
        assertNotNull(result);
        assertEquals("Test Produit", result.getNom());
        assertEquals(new BigDecimal("99.99"), result.getPrixUnitaire());
        verify(produitRepository).save(any(Produit.class));
    }
    
    @Test
    void updateProduit_WhenExists_ShouldUpdateAndReturnProduit() {
        // Given
        Produit existingProduit = new Produit(1L, "Old Name", "Old Description", new BigDecimal("50.00"));
        when(produitRepository.findById(1L)).thenReturn(Optional.of(existingProduit));
        when(produitRepository.save(any(Produit.class))).thenReturn(produit);
        
        // When
        Optional<Produit> result = produitService.updateProduit(1L, produitDto);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals("Test Produit", result.get().getNom());
        verify(produitRepository).findById(1L);
        verify(produitRepository).save(any(Produit.class));
    }
    
    @Test
    void updateProduit_WhenNotExists_ShouldReturnEmpty() {
        // Given
        when(produitRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When
        Optional<Produit> result = produitService.updateProduit(1L, produitDto);
        
        // Then
        assertFalse(result.isPresent());
        verify(produitRepository).findById(1L);
        verify(produitRepository, never()).save(any(Produit.class));
    }
    
    @Test
    void deleteProduit_WhenExists_ShouldReturnTrue() {
        // Given
        when(produitRepository.existsById(1L)).thenReturn(true);
        doNothing().when(produitRepository).deleteById(1L);
        
        // When
        boolean result = produitService.deleteProduit(1L);
        
        // Then
        assertTrue(result);
        verify(produitRepository).existsById(1L);
        verify(produitRepository).deleteById(1L);
    }
    
    @Test
    void deleteProduit_WhenNotExists_ShouldReturnFalse() {
        // Given
        when(produitRepository.existsById(1L)).thenReturn(false);
        
        // When
        boolean result = produitService.deleteProduit(1L);
        
        // Then
        assertFalse(result);
        verify(produitRepository).existsById(1L);
        verify(produitRepository, never()).deleteById(1L);
    }
    
    @Test
    void searchProduits_ShouldReturnMatchingProduits() {
        // Given
        List<Produit> produits = Arrays.asList(produit);
        when(produitRepository.findByNomContainingIgnoreCase("test")).thenReturn(produits);
        
        // When
        List<Produit> result = produitService.searchProduits("test");
        
        // Then
        assertEquals(1, result.size());
        assertEquals("Test Produit", result.get(0).getNom());
        verify(produitRepository).findByNomContainingIgnoreCase("test");
    }
}