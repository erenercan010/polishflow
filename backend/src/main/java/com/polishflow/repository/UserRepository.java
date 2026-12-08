package com.polishflow.repository;

import com.polishflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data writes the implementation for us. JpaRepository already provides
 * save, findById, delete, ... and the methods below are turned into SQL from
 * their names (findByEmail -> WHERE email = ?).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
