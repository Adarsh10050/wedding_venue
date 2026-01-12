package com.wedding.venuebooking.controller;

import com.wedding.venuebooking.service.CustomUserDetails;
import com.wedding.venuebooking.security.JwtService;
import com.wedding.venuebooking.payload.LoginRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // ================= LOGIN ROUTES =================
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request,
                                        HttpServletResponse response) {
        return authenticate(request, response, "ADMIN", "adminToken");
    }

    @PostMapping("/customer/login")
    public ResponseEntity<?> customerLogin(@RequestBody LoginRequest request,
                                           HttpServletResponse response) {
        return authenticate(request, response, "USER", "customerToken");
    }

    @PostMapping("/owner/login")
    public ResponseEntity<?> ownerLogin(@RequestBody LoginRequest request,
                                        HttpServletResponse response) {
        return authenticate(request, response, "OWNER", "ownerToken");
    }

    // ================= HELPER METHOD =================
    private ResponseEntity<?> authenticate(LoginRequest request,
                                           HttpServletResponse response,
                                           String expectedRole,
                                           String cookieName) {

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();

        // Check role
        if (!expectedRole.equals(userDetails.getUser().getRole())) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Unauthorized"));
        }

        // Generate JWT token
        String token = jwtService.generateToken(
                userDetails.getUser().getEmail(),
                userDetails.getUser().getRole()
        );

        // Set cookie (optional)
        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(false) // true in production
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .build();
        response.addHeader("Set-Cookie", cookie.toString());

        // Return token + role + email
        return ResponseEntity.ok(Map.of(
                "token", token,
                "role", userDetails.getUser().getRole(),
                "email", userDetails.getUser().getEmail()
        ));
    }
}
