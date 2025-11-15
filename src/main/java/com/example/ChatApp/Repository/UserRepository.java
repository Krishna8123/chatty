package com.example.ChatApp.Repository;


import com.example.ChatApp.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA automatically implements this method.
    // It is crucial for fetching user details during authentication.
    Optional<User> findByUsername(String username);
}
