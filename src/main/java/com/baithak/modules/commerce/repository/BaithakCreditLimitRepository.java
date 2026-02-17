package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakCreditLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BaithakCreditLimitRepository extends JpaRepository<BaithakCreditLimit, Integer> {
    Optional<BaithakCreditLimit> findByBaithak_BaithakId(Integer baithakId);
}
