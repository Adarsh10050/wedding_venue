package com.wedding.venuebooking.controller;

import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth/owner")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class OwnerController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public OwnerController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ----------------- SIGNUP -----------------
    @PostMapping("/signup")
    public ResponseEntity<?> registerOwner(@RequestBody User request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already exists"));
        }

        User owner = new User();
        owner.setName(request.getName());
        owner.setEmail(request.getEmail());
        owner.setPhone(request.getPhone());
        owner.setPassword(passwordEncoder.encode(request.getPassword()));
        owner.setRole("OWNER");

        userRepository.save(owner);

        return ResponseEntity.ok(Map.of("message", "Owner registered successfully"));
    }

    // ❌ LOGIN removed — handled in AuthController
}
