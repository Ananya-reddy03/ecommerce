package com.ecommerce.backend.service;

import com.ecommerce.backend.config.JwtUtil;
import com.ecommerce.backend.dto.JwtResponse;
import com.ecommerce.backend.dto.LoginRequest;
import com.ecommerce.backend.dto.SignupRequest;
import com.ecommerce.backend.entity.Admin;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.exception.InvalidCredentialsException;
import com.ecommerce.backend.repository.AdminRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       AdminRepository adminRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // USER SIGNUP
    public void signup(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
    }

    // ✅ SINGLE LOGIN (ADMIN + USER)
    public JwtResponse login(LoginRequest request) {

        // 1️⃣ ADMIN LOGIN
        Optional<Admin> adminOpt =
                adminRepository.findByusername(request.getUsername());

        if (adminOpt.isPresent()) {

            Admin admin = adminOpt.get();

            if (!passwordEncoder.matches(
                    request.getPassword(),
                    admin.getPassword())) {
                throw new RuntimeException("Invalid Credentials");
            }

            // ⚠️ ADMIN HAS NO USER TABLE FK
            // Use adminId as negative or separate logic
            String token = jwtUtil.generateToken(
                    admin.getId(),                     // 👈 IMPORTANT
                    admin.getUsername(),
                    admin.getRole().name()
            );

            return new JwtResponse(token, admin.getRole().name());
        }

        // 2️⃣ USER LOGIN
        User user = userRepository.findByEmail(request.getUsername())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid email"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(
                user.getId(),                         // 👈 FIX
                user.getEmail(),
                user.getRole().name()
        );

        return new JwtResponse(token, user.getRole().name());
    }
}
