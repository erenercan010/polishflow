package com.polishflow.repository;

import com.polishflow.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /**
     * Loads the user and locks the row until the transaction ends
     * (SELECT ... FOR UPDATE). A second request for the same user waits here,
     * so two requests arriving together cannot both create today's lesson.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
}
