package com.example.ChatApp.Controller;

import com.example.ChatApp.Service.JwtTokenProvider;
import com.example.ChatApp.Service.UserService;
import com.example.ChatApp.Model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // --- Request Body DTO (for simplicity/demonstration) ---
    public static class AuthRequest {
        public String username;
        public String password;
        public String displayName;
    }
    // -----------------------------------------------------------

    // Constructor Injection (Best Practice)
    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider tokenProvider,
                          UserService userService,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody AuthRequest authRequest) {
        if (userService.findByUsername(authRequest.username).isPresent()) {
            return new ResponseEntity<>("Username is already taken!", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setUsername(authRequest.username);
        // 🔑 HASH PASSWORD
        user.setPassword(passwordEncoder.encode(authRequest.password));
        user.setDisplayName(authRequest.displayName);

        userService.registerUser(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
/*
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody AuthRequest authRequest) {

        try {
            // 1. Authenticate user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.username,
                            authRequest.password
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 2. Generate JWT (now fixed to handle your custom User model)
            String jwt = tokenProvider.generateToken(authentication);

            // 3. Return token
            Map<String, String> response = new HashMap<>();
            response.put("accessToken", jwt);
            response.put("tokenType", "Bearer");

            return ResponseEntity.ok(response);

        } catch (org.springframework.security.core.AuthenticationException e) {
            // Returns 401 Unauthorized for bad credentials
            Map<String, String> error = new HashMap<>();
            error.put("message", "Invalid username or password.");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }
    }*/

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody AuthRequest authRequest) {

        try {
            // 1. Authenticate user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.username,
                            authRequest.password
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 2. Generate JWT
            String jwt = tokenProvider.generateToken(authentication);

            // debug logging (prints to backend console)
            System.out.println("✅ Generated JWT (first 100 chars): " + (jwt != null ? jwt.substring(0, Math.min(jwt.length(), 100)) : "null"));

            // 3. Return token under multiple keys (compatibility)
            Map<String, String> response = new HashMap<>();
            response.put("accessToken", jwt);
            response.put("token", jwt);
            response.put("jwt", jwt);
            response.put("tokenType", "Bearer");

            return ResponseEntity.ok(response);

        } catch (org.springframework.security.core.AuthenticationException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Invalid username or password.");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }
    }

}