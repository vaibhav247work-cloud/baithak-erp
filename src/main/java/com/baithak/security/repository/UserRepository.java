package com.baithak.security.repository;

import com.baithak.security.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles LEFT JOIN FETCH u.credential WHERE u.email = :email")
    Optional<User> findByEmailWithRolesAndCredential(String email);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
