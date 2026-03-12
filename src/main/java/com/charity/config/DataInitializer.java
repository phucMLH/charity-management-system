package com.charity.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.charity.model.Role;
import com.charity.repository.RoleRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(RoleRepository roleRepository) {
        return args -> {
            if (roleRepository.count() == 0) {
                roleRepository.save(Role.builder()
                        .name(Role.RoleName.ROLE_USER)
                        .build());
                
                roleRepository.save(Role.builder()
                        .name(Role.RoleName.ROLE_ORGANIZER)
                        .build());
                
                roleRepository.save(Role.builder()
                        .name(Role.RoleName.ROLE_ADMIN)
                        .build());
                
                System.out.println("Roles initialized successfully!");
            }
        };
    }
}
