package com.boutique.controller;

import com.boutique.dto.ProduitDto;
import com.boutique.entity.Produit;
import com.boutique.service.ProduitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProduitControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ProduitService produitService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Produit produit;
    private ProduitDto produitDto;
    
    @BeforeEach
    void setUp() {
        produit = new Produit(1L, "Test Produit", "Description test", new BigDecimal("99.99"));
        produitDto = new ProduitDto(null, "Test Produit", "Description test", new BigDecimal("99.99"));
    }
    
    @Test
    void getAllProduits_ShouldReturnPageOfProduits() throws Exception {
        Page<Produit> page = new PageImpl<>(Arrays.asList(produit));
        when(produitService.getAllProduits(any(PageRequest.class))).thenReturn(page);
        
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].nom").value("Test Produit"));
    }
    
    @Test
    void getProduitById_WhenExists_ShouldReturnProduit() throws Exception {
        when(produitService.getProduitById(1L)).thenReturn(Optional.of(produit));
        
        mockMvc.perform(get("/api/produits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Test Produit"))
                .andExpect(jsonPath("$.prixUnitaire").value(99.99));
    }
    
    @Test
    void getProduitById_WhenNotExists_ShouldReturn404() throws Exception {
        when(produitService.getProduitById(1L)).thenReturn(Optional.empty());
        
        mockMvc.perform(get("/api/produits/1"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @WithMockUser(roles = "CLIENT")
    void createProduit_WithClientRole_ShouldCreateProduit() throws Exception {
        when(produitService.createProduit(any(ProduitDto.class))).thenReturn(produit);
        
        mockMvc.perform(post("/api/produits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produitDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Test Produit"));
    }
    
    @Test
    @WithMockUser(roles = "MANAGER")
    void createProduit_WithManagerRole_ShouldCreateProduit() throws Exception {
        when(produitService.createProduit(any(ProduitDto.class))).thenReturn(produit);
        
        mockMvc.perform(post("/api/produits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produitDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Test Produit"));
    }
    
    @Test
    void createProduit_WithoutAuth_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/produits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produitDto)))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @WithMockUser(roles = "MANAGER")
    void updateProduit_WithManagerRole_ShouldUpdateProduit() throws Exception {
        when(produitService.updateProduit(eq(1L), any(ProduitDto.class))).thenReturn(Optional.of(produit));
        
        mockMvc.perform(put("/api/produits/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produitDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Test Produit"));
    }
    
    @Test
    @WithMockUser(roles = "CLIENT")
    void updateProduit_WithClientRole_ShouldReturn403() throws Exception {
        mockMvc.perform(put("/api/produits/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(produitDto)))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteProduit_WithManagerRole_ShouldDeleteProduit() throws Exception {
        when(produitService.deleteProduit(1L)).thenReturn(true);
        
        mockMvc.perform(delete("/api/produits/1"))
                .andExpect(status().isNoContent());
    }
    
    @Test
    @WithMockUser(roles = "CLIENT")
    void deleteProduit_WithClientRole_ShouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/produits/1"))
                .andExpect(status().isForbidden());
    }
    
    @Test
    void searchProduits_ShouldReturnMatchingProduits() throws Exception {
        when(produitService.searchProduits("test")).thenReturn(Arrays.asList(produit));
        
        mockMvc.perform(get("/api/produits/search")
                .param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nom").value("Test Produit"));
    }
}