package com.ecommerce.backend.config;

import com.ecommerce.backend.entity.Admin;
import com.ecommerce.backend.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner seedAdmin(AdminRepository adminRepository,
                                PasswordEncoder passwordEncoder) {

        return args -> {
            if (adminRepository.findByusername("admin").isEmpty()) {

                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                adminRepository.save(admin);

                System.out.println("✅ Admin user created");
            }
        };
    }
}
