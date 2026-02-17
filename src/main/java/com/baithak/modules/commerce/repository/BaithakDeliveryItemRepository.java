package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakDeliveryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BaithakDeliveryItemRepository extends JpaRepository<BaithakDeliveryItem, Integer> {
    List<BaithakDeliveryItem> findByDelivery_DeliveryId(Integer deliveryId);
}
