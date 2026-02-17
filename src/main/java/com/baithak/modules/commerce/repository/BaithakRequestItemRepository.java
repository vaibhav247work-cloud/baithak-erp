package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakRequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BaithakRequestItemRepository extends JpaRepository<BaithakRequestItem, Integer> {
    List<BaithakRequestItem> findByRequest_RequestId(Integer requestId);
}
