package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakAdvancePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaithakAdvancePaymentRepository extends JpaRepository<BaithakAdvancePayment, Integer> {
}
