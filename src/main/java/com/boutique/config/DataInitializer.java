package com.boutique.config;

import com.boutique.entity.Role;
import com.boutique.entity.Utilisateur;
import com.boutique.repository.RoleRepository;
import com.boutique.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeUsers();
    }
    
    private void initializeRoles() {
        if (!roleRepository.existsByNom("CLIENT")) {
            Role clientRole = new Role("CLIENT");
            roleRepository.save(clientRole);
            log.info("Rôle CLIENT créé");
        }
        
        if (!roleRepository.existsByNom("MANAGER")) {
            Role managerRole = new Role("MANAGER");
            roleRepository.save(managerRole);
            log.info("Rôle MANAGER créé");
        }
    }
    
    private void initializeUsers() {
        Role clientRole = roleRepository.findByNom("CLIENT").orElseThrow();
        Role managerRole = roleRepository.findByNom("MANAGER").orElseThrow();
        
        // Créer 1 manager
        if (!utilisateurRepository.existsByUsername("manager")) {
            Utilisateur manager = new Utilisateur();
            manager.setUsername("manager");
            manager.setEmail("manager@boutique.com");
            manager.setPassword(passwordEncoder.encode("password"));
            manager.setRoles(Set.of(managerRole));
            utilisateurRepository.save(manager);
            log.info("Utilisateur manager créé");
        }
        
        // Créer 4 clients
        for (int i = 1; i <= 4; i++) {
            String username = "client" + i;
            if (!utilisateurRepository.existsByUsername(username)) {
                Utilisateur client = new Utilisateur();
                client.setUsername(username);
                client.setEmail(username + "@boutique.com");
                client.setPassword(passwordEncoder.encode("password"));
                client.setRoles(Set.of(clientRole));
                utilisateurRepository.save(client);
                log.info("Utilisateur {} créé", username);
            }
        }
    }
}