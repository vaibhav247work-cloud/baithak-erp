package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;

@Repository
public interface BaithakBillRepository extends JpaRepository<BaithakBill, Integer> {

    /** Sum of all unpaid bill amounts for a baithak (total - paid). */
    @Query("SELECT COALESCE(SUM(b.totalAmount - b.paidAmount), 0) FROM BaithakBill b " +
            "WHERE b.baithak.baithakId = :baithakId AND b.status != 'CANCELLED'")
    BigDecimal sumOutstandingByBaithakId(Integer baithakId);
}
