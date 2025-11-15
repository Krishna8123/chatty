package com.example.ChatApp.Service;

import com.example.ChatApp.Model.User;
import com.example.ChatApp.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user, including display name and hashing the password.
     */
    public User registerNewUser(String username, String rawPassword, String displayName) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already taken: " + username);
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setDisplayName(displayName);
        newUser.setPassword(passwordEncoder.encode(rawPassword));

        return userRepository.save(newUser);
    }

    /**
     * Finds a user by username.
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // 💡 Helper method used in AuthController to save full User object
    public User registerUser(User user) {
        return userRepository.save(user);
    }

    // 🔑 NEW METHOD FOR WEBSOCKET EVENT LISTENER (Presence Tracking)
    /**
     * Updates the user's online status based on WebSocket connection events.
     */
    public void updateUserOnlineStatus(String username, boolean online) {
        Optional<User> optionalUser = findByUsername(username);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            // Set the new status
            user.setOnline(online);
            userRepository.save(user);
        } else {
            // Log a warning if a principal is found but the user entity doesn't exist
            System.err.println("Warning: User not found during status update: " + username);
        }
    }
}