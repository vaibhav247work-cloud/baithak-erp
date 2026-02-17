package com.baithak.modules.schedule.repository;

import com.baithak.modules.schedule.entity.Type;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeRepository extends JpaRepository<Type, Integer> {
    boolean existsByTypeName(String typeName);
}
