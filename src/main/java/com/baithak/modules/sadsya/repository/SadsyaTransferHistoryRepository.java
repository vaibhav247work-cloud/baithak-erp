package com.baithak.modules.sadsya.repository;

import com.baithak.modules.sadsya.entity.SadsyaTransferHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for SadsyaTransferHistory entity.
 */
@Repository
public interface SadsyaTransferHistoryRepository extends JpaRepository<SadsyaTransferHistory, Integer> {

    List<SadsyaTransferHistory> findBySadsya_SadsyaIdOrderByTransferDateDesc(Integer sadsyaId);
}
