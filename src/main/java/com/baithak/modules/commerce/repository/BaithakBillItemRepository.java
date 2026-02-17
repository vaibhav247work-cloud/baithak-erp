package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakBillItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaithakBillItemRepository extends JpaRepository<BaithakBillItem, Integer> {
}
