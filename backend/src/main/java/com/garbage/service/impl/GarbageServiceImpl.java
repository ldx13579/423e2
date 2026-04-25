package com.garbage.service.impl;

import com.garbage.entity.GarbageCategory;
import com.garbage.entity.GarbageItem;
import com.garbage.repository.GarbageCategoryRepository;
import com.garbage.repository.GarbageItemRepository;
import com.garbage.service.GarbageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GarbageServiceImpl implements GarbageService {

    @Autowired
    private GarbageCategoryRepository categoryRepository;

    @Autowired
    private GarbageItemRepository itemRepository;

    @Override
    public List<GarbageCategory> getAllCategories() {
        return categoryRepository.findAllByOrderBySortAsc();
    }

    @Override
    public GarbageCategory getCategoryById(Long id) {
        Optional<GarbageCategory> category = categoryRepository.findById(id);
        return category.orElse(null);
    }

    @Override
    public List<GarbageItem> getItemsByCategoryId(Long categoryId) {
        return itemRepository.findByCategoryId(categoryId);
    }

    @Override
    public GarbageItem getItemById(Long id) {
        Optional<GarbageItem> item = itemRepository.findById(id);
        return item.orElse(null);
    }

    @Override
    public List<GarbageItem> searchGarbage(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return itemRepository.findAllByOrderBySortAsc();
        }
        return itemRepository.searchByNameOrAlias(keyword.trim());
    }

    @Override
    public List<GarbageItem> voiceSearch(String voiceText) {
        if (voiceText == null || voiceText.trim().isEmpty()) {
            return itemRepository.findAllByOrderBySortAsc();
        }
        
        String processedText = processVoiceText(voiceText.trim());
        return itemRepository.searchByNameOrAlias(processedText);
    }

    private String processVoiceText(String voiceText) {
        String result = voiceText;
        
        result = result.replace("是什么垃圾", "");
        result = result.replace("属于什么垃圾", "");
        result = result.replace("我要扔", "");
        result = result.replace("请帮我查", "");
        result = result.replace("帮我查一下", "");
        result = result.replace("请问", "");
        result = result.replace("。", "");
        result = result.replace("？", "");
        result = result.replace("!", "");
        result = result.replace(" ", "");
        
        return result.trim();
    }
}
