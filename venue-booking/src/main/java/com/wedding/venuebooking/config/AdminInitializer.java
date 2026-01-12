package com.wedding.venuebooking.config;

import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner initUsers() {
        return args -> {
            try {
                // Admin
                String adminEmail = "adarshdev85219@gmail.com";
                if (!userRepository.existsByEmail(adminEmail)) {
                    User admin = new User();
                    admin.setEmail(adminEmail);
                    admin.setPassword(passwordEncoder.encode("Adarsh@123"));
                    admin.setRole("ADMIN");  // ✅ STRING
                    admin.setName("Admin");
                    admin.setPhone("8521976815");
                    userRepository.save(admin);
                    System.out.println("✅ Admin created");
                } else {
                    System.out.println("ℹ️ Admin already exists");
                }

                // Owner
                String ownerEmail = "vendor@test.com";
                if (!userRepository.existsByEmail(ownerEmail)) {
                    User owner = new User();
                    owner.setEmail(ownerEmail);
                    owner.setPassword(passwordEncoder.encode("Owner@123"));
                    owner.setRole("OWNER"); // ✅ STRING
                    owner.setName("Vendor");
                    owner.setPhone("1111111111");
                    userRepository.save(owner);
                    System.out.println("✅ Owner created");
                } else {
                    System.out.println("ℹ️ Owner already exists");
                }

                // Customer
                String customerEmail = "customer@test.com";
                if (!userRepository.existsByEmail(customerEmail)) {
                    User customer = new User();
                    customer.setEmail(customerEmail);
                    customer.setPassword(passwordEncoder.encode("Customer@123"));
                    customer.setRole("USER"); // ✅ STRING
                    customer.setName("Customer");
                    customer.setPhone("2222222222");
                    userRepository.save(customer);
                    System.out.println("✅ Customer created");
                } else {
                    System.out.println("ℹ️ Customer already exists");
                }

            } catch (Exception e) {
                System.out.println("❌ User creation failed: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}
