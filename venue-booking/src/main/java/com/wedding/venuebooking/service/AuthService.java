package com.wedding.venuebooking.service;

import com.wedding.venuebooking.dto.LoginRequest;
import com.wedding.venuebooking.dto.SignupRequest;
import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.repository.UserRepository;
import com.wedding.venuebooking.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // ✅ SIGNUP
    public String signup(SignupRequest request) {

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if (existingUser.isPresent()) {
            return "Error: Email already registered";
        }

        User user = new User();
        user.setName(request.getName());          // ✅ FIXED
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());        // ✅ FIXED
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // 🔥 ROLE AS STRING (NOT ENUM)
        user.setRole("USER");

        userRepository.save(user);
        return "User registered successfully";
    }

    // ✅ LOGIN
    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Error: User not found"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new RuntimeException("Error: Invalid password");
        }

        // 🔥 GENERATE TOKEN WITH ROLE
        return jwtUtil.generateToken(
                user.getEmail(),
                user.getRole()   // ✅ NO .name()
        );
    }
}
