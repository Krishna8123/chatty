package com.example.ChatApp.Service;

        import com.example.ChatApp.Repository.UserRepository;
        import org.springframework.security.core.userdetails.UserDetails;
        import org.springframework.security.core.userdetails.UserDetailsService;
        import org.springframework.security.core.userdetails.UsernameNotFoundException;
        import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Constructor Injection: Spring automatically provides the UserRepository instance
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Locates the user based on the username. This method is called during login.
     * * @param username the username identifying the user whose data is required.
     * @return a fully populated UserDetails object (which is your User entity)
     * @throws UsernameNotFoundException if the user could not be found.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find the user from the database using the UserRepository
        return userRepository.findByUsername(username)
                // If the user is found, return the User object (which implements UserDetails).
                // Otherwise, throw a standard Spring Security exception.
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}