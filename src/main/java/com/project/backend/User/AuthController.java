package com.project.backend.User;

import com.project.backend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController — handles user registration, login, and token validation.
 *
 * Base URL : /api/v3/auth  (permitted without JWT in SecurityConfig)
 * CORS     : http://localhost:5173 (Vite dev server)
 *
 * Endpoints:
 *   POST /api/v3/auth/register  — create account, returns JWT
 *   POST /api/v3/auth/login     — validate credentials, returns JWT
 *   GET  /api/v3/auth/me        — validate existing JWT, returns user info
 *
 * The /me endpoint is used by LoginSuccess.jsx when the token was obtained
 * from GitHub OAuth but we want to confirm it is valid before navigating.
 */
@RestController
@RequestMapping("/api/v3/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {


    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (userService.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username is already taken");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());

        User savedUser = userService.createUser(user);
        String token = jwtService.generateToken(savedUser.getUsername());

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .username(savedUser.getUsername())
                .githubUsername(savedUser.getGithubUsername())
                .id(savedUser.getId())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        User user = userService.findByUsername(request.getUsername())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }

        String token = jwtService.generateToken(user.getUsername());

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .githubUsername(user.getGithubUsername())
                .id(user.getId())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Returns the currently authenticated user's profile.
     * Used by the frontend /login-success page to hydrate AuthContext after OAuth redirect.
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid token");
        }
        String token = authHeader.substring(7);
        String username = jwtService.extractUsername(token);

        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .githubUsername(user.getGithubUsername())
                .id(user.getId())
                .build();

        return ResponseEntity.ok(response);
    }
}
