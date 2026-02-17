package com.baithak.modules.baithak.repository;

import com.baithak.modules.baithak.entity.Baithak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Baithak entity.
 */
@Repository
public interface BaithakRepository extends JpaRepository<Baithak, Integer> {

    boolean existsByBaithakName(String baithakName);

    List<Baithak> findByParentBaithak_BaithakId(Integer parentBaithakId);

    boolean existsByBaithakroom_BaithakroomId(Integer baithakroomId);
}
