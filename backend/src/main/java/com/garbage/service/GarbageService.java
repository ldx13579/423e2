package com.garbage.service;

import com.garbage.entity.GarbageCategory;
import com.garbage.entity.GarbageItem;

import java.util.List;

public interface GarbageService {
    List<GarbageCategory> getAllCategories();
    GarbageCategory getCategoryById(Long id);
    List<GarbageItem> getItemsByCategoryId(Long categoryId);
    GarbageItem getItemById(Long id);
    List<GarbageItem> searchGarbage(String keyword);
    List<GarbageItem> voiceSearch(String voiceText);
}
