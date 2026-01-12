package com.wedding.venuebooking.service;

import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.payload.LoginRequest;
import com.wedding.venuebooking.payload.SignupRequest;
import com.wedding.venuebooking.repository.UserRepository;
import com.wedding.venuebooking.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Owner registration
    public ResponseEntity<?> registerOwner(SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email already exists"));
        }

        User owner = new User();
        owner.setName(request.getName());
        owner.setEmail(request.getEmail());
        owner.setPassword(passwordEncoder.encode(request.getPassword()));
        owner.setPhone(request.getPhone());

        // ✅ ROLE AS STRING
        owner.setRole("OWNER");

        userRepository.save(owner);
        return ResponseEntity.ok(Map.of("message", "Owner registered successfully"));
    }

    // Owner login
    public ResponseEntity<?> loginOwner(LoginRequest request) {
        try {
            var auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            var userDetails = (CustomUserDetails) auth.getPrincipal();

            // ✅ STRING COMPARISON
            if (!"OWNER".equals(userDetails.getUser().getRole())) {
                return ResponseEntity.status(403)
                        .body(Map.of("message", "Not an owner"));
            }

            String token = jwtService.generateToken(
                    userDetails.getUser().getEmail(),
                    userDetails.getUser().getRole()   // ✅ role as string
            );

            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid credentials"));
        }
    }
}
