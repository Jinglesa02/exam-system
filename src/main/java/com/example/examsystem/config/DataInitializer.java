package com.example.examsystem.config;

import com.example.examsystem.model.Role;
import com.example.examsystem.repository.UserRepository;
import com.example.examsystem.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Creates a default admin account on first startup so there's always a way in.
 * Login: admin@examsystem.com / admin123
 * Change this password immediately after first login in a real deployment.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@examsystem.com")) {
            userService.register("System Admin", "admin@examsystem.com", "admin123", Role.ADMIN);
            System.out.println(">>> Default admin created: admin@examsystem.com / admin123");
        }
    }
}
