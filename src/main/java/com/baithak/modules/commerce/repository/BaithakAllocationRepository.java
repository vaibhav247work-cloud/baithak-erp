package com.baithak.modules.commerce.repository;

import com.baithak.modules.commerce.entity.BaithakAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BaithakAllocationRepository extends JpaRepository<BaithakAllocation, Integer> {
}
