package com.example.calculator.initializer;

import com.example.calculator.model.UserEntity;
import com.example.calculator.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        if (userRepository.findByUsername("superadmin").isEmpty()) {
            UserEntity superadmin = new UserEntity();
            superadmin.setUsername("superadmin");
            superadmin.setPassword(passwordEncoder.encode("supersecret"));
            superadmin.setRole("ROLE_SUPERADMIN");
            userRepository.save(superadmin);
        }
    }
}

