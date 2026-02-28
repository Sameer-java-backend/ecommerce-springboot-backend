package com.project.controller;

import com.project.config.JwtUtil;
import com.project.dto.AuthResponse;
import com.project.dto.LoginRequest;
import com.project.entities.User;
import com.project.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        
        
        // Agar password galat hua, toh yeh yahi par error phek dega (Exception throw karega)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. Agar login pass ho gaya, toh Token Generate karo
        if (authentication.isAuthenticated()) {
            String token = jwtUtil.generateToken(request.getEmail());
            
            // Database se user nikal kar role check karte hain
            User user = userRepository.findByEmail(request.getEmail());
            
            
            AuthResponse response = new AuthResponse(token, user.getEmail(), user.getRole());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            throw new RuntimeException("Invalid Access");
        }
    }
}