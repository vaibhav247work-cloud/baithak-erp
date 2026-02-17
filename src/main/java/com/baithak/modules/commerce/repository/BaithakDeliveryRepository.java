package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaithakDeliveryRepository extends JpaRepository<BaithakDelivery, Integer> {
}
