package com.baithak.modules.nirupankarte.repository;

import com.baithak.modules.nirupankarte.entity.Nirupankarte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Nirupankarte entity.
 */
@Repository
public interface NirupankarteRepository extends JpaRepository<Nirupankarte, Integer> {

    boolean existsByLectureRoll(String lectureRoll);
}
