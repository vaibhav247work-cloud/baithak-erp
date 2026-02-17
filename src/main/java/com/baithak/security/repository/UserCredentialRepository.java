package com.baithak.security.repository;

import com.baithak.security.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for UserCredential entity.
 */
@Repository
public interface UserCredentialRepository extends JpaRepository<UserCredential, Integer> {
}
