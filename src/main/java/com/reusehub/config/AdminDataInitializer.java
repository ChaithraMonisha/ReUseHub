package com.reusehub.config;

import com.reusehub.entity.AppUser;
import com.reusehub.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminDataInitializer(AppUserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String adminEmail = "admin@reusehub.com";

        if (!userRepository.existsByEmail(adminEmail)) {

            AppUser admin = new AppUser();

            admin.setFullName("ReUseHub Administrator");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setPhone("0000000000");
            admin.setAddress("ReUseHub Administration");
            admin.setRole("ADMIN");

            userRepository.save(admin);

            System.out.println("ReUseHub Admin Account Created Successfully!");
        }
    }
}