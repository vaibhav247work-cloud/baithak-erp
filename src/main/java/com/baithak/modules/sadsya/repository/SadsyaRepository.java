package com.baithak.modules.sadsya.repository;

import com.baithak.modules.sadsya.entity.Sadsya;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Sadsya entity.
 */
@Repository
public interface SadsyaRepository extends JpaRepository<Sadsya, Integer> {

    boolean existsBySadsyaNo(String sadsyaNo);

    /**
     * Find sadsya by ID with pessimistic write lock for transfer operations.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sadsya s WHERE s.sadsyaId = :id")
    Optional<Sadsya> findByIdForUpdate(Integer id);
}
