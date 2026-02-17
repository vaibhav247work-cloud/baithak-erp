package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakBillPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaithakBillPaymentRepository extends JpaRepository<BaithakBillPayment, Integer> {
}
