package com.diseaseportal.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.diseaseportal.entity.User; // Updated import path
import com.diseaseportal.entity.Role; // Add Role import
import com.diseaseportal.service.UserService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    // Test endpoint
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("User Controller is working!");
    }

    // Register new user
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> userData) {
        try {
            User user = new User();
            user.setUsername(userData.get("username"));
            user.setEmail(userData.get("email"));
            user.setPassword(userData.get("password"));
            user.setRole(Role.USER); // Use Role enum instead of String
            
            User savedUser = userService.registerUser(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("userId", savedUser.getUserId());
            response.put("username", savedUser.getUsername());
            response.put("role", savedUser.getRole().toString()); // Convert enum to string for JSON
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    // Login user
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");
            
            User user = userService.loginUser(username, password);
            
            if (user != null) {
                Map<String, Object> response = new HashMap<>();
                
                // Create user info for frontend (without password)
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", user.getUserId());
                userInfo.put("username", user.getUsername());
                userInfo.put("email", user.getEmail());
                userInfo.put("role", user.getRole().toString()); // Convert enum to string
                
                response.put("user", userInfo);
                response.put("token", "session_" + user.getUserId() + "_" + System.currentTimeMillis());
                response.put("message", "Login successful");
                response.put("accessLevel", "premium");
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(401).body("Invalid username or password");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }
    }

    // Validate token
    @PostMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestBody Map<String, String> tokenData) {
        try {
            String token = tokenData.get("token");
            if (token != null && token.startsWith("session_")) {
                Map<String, Object> response = new HashMap<>();
                response.put("valid", true);
                response.put("message", "Token is valid");
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("valid", false);
                response.put("message", "Invalid token");
                return ResponseEntity.status(401).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("valid", false);
            response.put("message", "Token validation failed");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Get all users
    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(
            @RequestHeader(value = "X-ADMIN-SETUP-TOKEN", required = false) String setupToken,
            @RequestBody(required = false) Map<String, String> body
    ) {
        // 1) Validate secret token from environment (set it once locally)
        String expected = System.getenv("ADMIN_SETUP_TOKEN");
        if (expected == null || expected.isBlank()) {
            expected = "change-this-in-env"; // for local only; replace via ENV before using
        }
        if (setupToken == null || !setupToken.equals(expected)) {
            return ResponseEntity.status(403).body("Forbidden: invalid setup token");
        }

        // 2) If an admin already exists, avoid creating another
        if (userService.existsByRole(Role.ADMIN)) {
            return ResponseEntity.ok("Admin already exists. No action taken.");
        }

        // 3) Read body or fall back to defaults
        String username = body != null && body.get("username") != null ? body.get("username") : "admin";
        String email = body != null && body.get("email") != null ? body.get("email") : "admin@diseaseportal.com";
        String password = body != null && body.get("password") != null ? body.get("password") : "Admin@12345";

        // 4) Uniqueness checks
        if (userService.findByUsername(username) != null) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        if (userService.findByEmail(email) != null) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        // 5) Create admin (note: hash in production)
        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(password);
        admin.setRole(Role.ADMIN);

        User saved = userService.registerUser(admin);

        return ResponseEntity.ok(Map.of(
            "message", "Admin created successfully",
            "userId", saved.getUserId(),
            "username", saved.getUsername(),
            "role", saved.getRole().toString()
        ));
    }


}
