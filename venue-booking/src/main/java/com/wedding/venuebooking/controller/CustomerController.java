package com.wedding.venuebooking.controller;

import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.payload.SignupRequest;
import com.wedding.venuebooking.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth/customer")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class CustomerController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerController(UserRepository userRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= CUSTOMER SIGNUP =================
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email already exists"));
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // ✅ Role stored as STRING
        user.setRole("USER");

        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of("message", "Customer registered successfully")
        );
    }
}
