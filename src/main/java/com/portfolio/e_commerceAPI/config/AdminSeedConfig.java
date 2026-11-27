package com.portfolio.e_commerceAPI.config;

import com.portfolio.e_commerceAPI.entities.User;
import com.portfolio.e_commerceAPI.entities.enums.Role;
import com.portfolio.e_commerceAPI.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class AdminSeedConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    public AdminSeedConfig(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.isBlank()) {
            System.out.println("ADMIN_PASSWORD nao configurado; seed de administrador ignorado");
            return;
        }

        if (userRepository.findByEmail(adminEmail).isPresent()) {
            System.out.println("Administrador ja cadastrado: " + adminEmail);
            return;
        }

        User admin = new User();
        admin.setName("Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);
        System.out.println("Administrador criado: " + adminEmail);
    }
}
