package com.baithak.modules.department.repository;

import com.baithak.modules.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Department entity.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    boolean existsByDeptName(String deptName);
}
