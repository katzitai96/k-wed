package com.kwed.admin;

import com.kwed.admin.dto.CreateUserRequest;
import com.kwed.user.User;
import com.kwed.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        // Log authentication for debugging
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("CREATE USER - Authentication: " + auth);
        System.out.println("CREATE USER - Authorities: " + auth.getAuthorities());
        
        User user = userService.createUser(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getPassword(),
                request.getRole()
        );
        return ResponseEntity.ok(user);
    }

    // Debug endpoint - remove after testing
    @GetMapping("/debug/auth")
    public ResponseEntity<String> debugAuth() {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok("Authenticated as: " + currentUser.getEmail() + " with role: " + currentUser.getRole());
    }

    // Test PreAuthorize - remove after testing
    @GetMapping("/debug/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> testAdminAccess() {
        return ResponseEntity.ok("PreAuthorize is working! You have ADMIN access.");
    }

    // Test without PreAuthorize - remove after testing
    @GetMapping("/debug/no-auth-test")
    public ResponseEntity<String> testNoAuth() {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok("No PreAuthorize check. Role: " + currentUser.getRole());
    }
}
