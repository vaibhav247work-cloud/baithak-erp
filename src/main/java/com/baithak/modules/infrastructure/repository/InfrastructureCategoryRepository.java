package com.baithak.modules.infrastructure.repository;

import com.baithak.modules.infrastructure.entity.InfrastructureCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InfrastructureCategoryRepository extends JpaRepository<InfrastructureCategory, Integer> {
    boolean existsByCategoryName(String categoryName);
}
