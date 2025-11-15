package com.example.ChatApp.Model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Stores the HASHED password

    private String displayName; // Name shown in chat (From project description)
    private boolean online = false; // For presence tracking

    // For simplicity, defining a basic fixed role. Can be expanded later.
    private static final String ROLE = "ROLE_USER";

    // --- Constructors ---

    public User() {}

    // --- UserDetails Interface Implementations ---

    // 🔑 Required by UserDetails
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(ROLE));
    }

    // 🔑 Required by UserDetails
    @Override
    public String getPassword() {
        return password;
    }

    // 🔑 Required by UserDetails
    @Override
    public String getUsername() {
        return username;
    }

    // --- Status Checkers (Return true for basic setup) ---
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    // --- Getters and Setters (For JPA/Service access) ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
}