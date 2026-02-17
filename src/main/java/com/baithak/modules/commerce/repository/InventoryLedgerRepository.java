package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.InventoryLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InventoryLedgerRepository extends JpaRepository<InventoryLedger, Integer> {
    List<InventoryLedger> findByItem_ItemIdOrderByCreatedAtDesc(Integer itemId);
}
