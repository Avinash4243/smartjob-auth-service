package com.smartjob.auth.repository;

import com.smartjob.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * UserRepository provides CRUD operations for User entities via Spring Data JPA.
 *
 * How it works:
 * - Extending JpaRepository<User, Long> automatically gives you methods like save, findById, findAll, delete, etc.
 * - Spring will generate the implementation at runtime; you only declare the interface.
 *
 * Custom query method:
 * - findByUsername(String username) is parsed by Spring Data based on its name.
 *   It resolves to "SELECT u FROM User u WHERE u.username = :username".
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Look up a user by their unique username.
     * @param username the username to search for
     * @return Optional containing the user if found, or empty if not.
     */
    Optional<User> findByUsername(String username);
}
