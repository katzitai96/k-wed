package com.kwed.auth;

import com.kwed.auth.dto.LoginRequest;
import com.kwed.auth.dto.LoginResponse;
import com.kwed.auth.dto.UserDto;
import com.kwed.security.JwtService;
import com.kwed.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        String token = jwtService.generateToken(user.getEmail());
        UserDto userDto = new UserDto(user);
        return ResponseEntity.ok(new LoginResponse(token, userDto));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = (String) authentication.getPrincipal();
        
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        return ResponseEntity.ok(new UserDto(user));
    }
    
    // Diagnostic endpoint - remove after testing
    @GetMapping("/check-admin")
    public ResponseEntity<String> checkAdmin() {
        var user = userRepository.findByEmail("admin@kwed.com");
        if (user.isPresent()) {
            return ResponseEntity.ok("Admin user exists. Role: " + user.get().getRole());
        }
        return ResponseEntity.ok("Admin user NOT found in database");
    }
    
    // Diagnostic endpoint - remove after testing
    @PostMapping("/test-password")
    public ResponseEntity<String> testPassword(@Valid @RequestBody LoginRequest request) {
        var user = userRepository.findByEmail(request.getEmail());
        if (user.isEmpty()) {
            return ResponseEntity.ok("User not found with email: " + request.getEmail());
        }
        
        String passwordFromRequest = request.getPassword();
        String hashFromDatabase = user.get().getPasswordHash();
        boolean matches = passwordEncoder.matches(passwordFromRequest, hashFromDatabase);
        
        return ResponseEntity.ok(String.format(
            "Email: %s%n" +
            "Password received length: %d%n" +
            "Hash from DB starts with: %s%n" +
            "Password matches: %b",
            request.getEmail(),
            passwordFromRequest.length(),
            hashFromDatabase.substring(0, Math.min(20, hashFromDatabase.length())),
            matches
        ));
    }
    
    // Diagnostic endpoint - generates correct hash
    @GetMapping("/generate-hash/{password}")
    public ResponseEntity<String> generateHash(@PathVariable String password) {
        String hash = passwordEncoder.encode(password);
        return ResponseEntity.ok("Hash for password: " + hash);
    }
}
