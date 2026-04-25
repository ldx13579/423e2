package com.garbage.repository;

import com.garbage.entity.GarbageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GarbageItemRepository extends JpaRepository<GarbageItem, Long> {
    List<GarbageItem> findByCategoryId(Long categoryId);
    
    @Query("SELECT g FROM GarbageItem g WHERE g.name LIKE %?1% OR g.alias LIKE %?1%")
    List<GarbageItem> searchByNameOrAlias(String keyword);
    
    List<GarbageItem> findAllByOrderBySortAsc();
}
