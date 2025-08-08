package com.boutique.security;

import com.boutique.service.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JwtUtilsTest {
    
    @Autowired
    private JwtUtils jwtUtils;
    
    private Authentication authentication;
    private UserDetailsImpl userDetails;
    
    @BeforeEach
    void setUp() {
        userDetails = new UserDetailsImpl(
                1L,
                "testuser",
                "test@example.com",
                "password",
                Arrays.asList(new SimpleGrantedAuthority("ROLE_CLIENT"))
        );
        
        authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }
    
    @Test
    void generateJwtToken_ShouldReturnValidToken() {
        // When
        String token = jwtUtils.generateJwtToken(authentication);
        
        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(jwtUtils.validateJwtToken(token));
    }
    
    @Test
    void getUserNameFromJwtToken_ShouldReturnCorrectUsername() {
        // Given
        String token = jwtUtils.generateJwtToken(authentication);
        
        // When
        String username = jwtUtils.getUserNameFromJwtToken(token);
        
        // Then
        assertEquals("testuser", username);
    }
    
    @Test
    void validateJwtToken_WithValidToken_ShouldReturnTrue() {
        // Given
        String token = jwtUtils.generateJwtToken(authentication);
        
        // When
        boolean isValid = jwtUtils.validateJwtToken(token);
        
        // Then
        assertTrue(isValid);
    }
    
    @Test
    void validateJwtToken_WithInvalidToken_ShouldReturnFalse() {
        // Given
        String invalidToken = "invalid.jwt.token";
        
        // When
        boolean isValid = jwtUtils.validateJwtToken(invalidToken);
        
        // Then
        assertFalse(isValid);
    }
    
    @Test
    void validateJwtToken_WithEmptyToken_ShouldReturnFalse() {
        // When
        boolean isValid = jwtUtils.validateJwtToken("");
        
        // Then
        assertFalse(isValid);
    }
}