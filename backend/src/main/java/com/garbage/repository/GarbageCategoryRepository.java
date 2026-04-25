package com.garbage.repository;

import com.garbage.entity.GarbageCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GarbageCategoryRepository extends JpaRepository<GarbageCategory, Long> {
    List<GarbageCategory> findAllByOrderBySortAsc();
}
