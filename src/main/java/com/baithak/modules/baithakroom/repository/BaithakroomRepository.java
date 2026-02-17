package com.baithak.modules.baithakroom.repository;

import com.baithak.modules.baithakroom.entity.Baithakroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Baithakroom entity.
 */
@Repository
public interface BaithakroomRepository extends JpaRepository<Baithakroom, Integer> {

    boolean existsByRoomName(String roomName);

    List<Baithakroom> findByIsActiveTrue();
}
