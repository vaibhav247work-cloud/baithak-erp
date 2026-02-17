package com.baithak.modules.infrastructure.repository;

import com.baithak.modules.infrastructure.entity.InfrastructureItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InfrastructureItemRepository extends JpaRepository<InfrastructureItem, Integer> {
    boolean existsByItemNameAndCategory_CategoryId(String itemName, Integer categoryId);
}
