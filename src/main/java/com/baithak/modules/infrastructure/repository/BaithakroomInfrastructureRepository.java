package com.baithak.modules.infrastructure.repository;

import com.baithak.modules.infrastructure.entity.BaithakroomInfrastructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaithakroomInfrastructureRepository extends JpaRepository<BaithakroomInfrastructure, Integer> {

    List<BaithakroomInfrastructure> findByBaithakroom_BaithakroomId(Integer baithakroomId);

    boolean existsByBaithakroom_BaithakroomIdAndItem_ItemId(Integer baithakroomId, Integer itemId);
}
