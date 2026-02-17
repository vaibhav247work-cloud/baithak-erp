package com.baithak.modules.staff.repository;

import com.baithak.modules.staff.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Staff entity.
 */
@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {
}
