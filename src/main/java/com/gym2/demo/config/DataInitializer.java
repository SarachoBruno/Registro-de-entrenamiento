package com.gym2.demo.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gym2.demo.entities.RoleEntity;
import com.gym2.demo.entities.RoleName;
import com.gym2.demo.entities.UserEntity;
import com.gym2.demo.repositories.RoleRepository;
import com.gym2.demo.repositories.UserRepository;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initData(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder encoder){
        return args ->{
            RoleEntity roleUser = roleRepo.findByName(RoleName.ROLE_USER).orElseGet(()-> roleRepo.save(new RoleEntity(null, RoleName.ROLE_USER)));
            RoleEntity roleAdmin = roleRepo.findByName(RoleName.ROLE_ADMIN).orElseGet(()-> roleRepo.save(new RoleEntity(null, RoleName.ROLE_ADMIN)));
            
            if (userRepo.findByUsername("admin").isEmpty()) {
                UserEntity admin = UserEntity.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(encoder.encode("admin123"))
                    .roles(new HashSet<>(Set.of(roleUser, roleAdmin)))
                    .build();
                userRepo.save(admin);
            }
        };
    }
}
