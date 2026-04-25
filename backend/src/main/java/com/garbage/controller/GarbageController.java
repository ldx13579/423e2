package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.GarbageCategory;
import com.garbage.entity.GarbageItem;
import com.garbage.service.GarbageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/garbage")
public class GarbageController {

    @Autowired
    private GarbageService garbageService;

    @GetMapping("/categories")
    public Result<List<GarbageCategory>> getAllCategories() {
        List<GarbageCategory> categories = garbageService.getAllCategories();
        return Result.success(categories);
    }

    @GetMapping("/categories/{id}")
    public Result<GarbageCategory> getCategoryById(@PathVariable Long id) {
        GarbageCategory category = garbageService.getCategoryById(id);
        if (category == null) {
            return Result.error(404, "分类不存在");
        }
        return Result.success(category);
    }

    @GetMapping("/categories/{categoryId}/items")
    public Result<List<GarbageItem>> getItemsByCategory(@PathVariable Long categoryId) {
        List<GarbageItem> items = garbageService.getItemsByCategoryId(categoryId);
        return Result.success(items);
    }

    @GetMapping("/items/{id}")
    public Result<GarbageItem> getItemById(@PathVariable Long id) {
        GarbageItem item = garbageService.getItemById(id);
        if (item == null) {
            return Result.error(404, "垃圾条目不存在");
        }
        return Result.success(item);
    }

    @GetMapping("/search")
    public Result<List<GarbageItem>> searchGarbage(@RequestParam(required = false) String keyword) {
        List<GarbageItem> items = garbageService.searchGarbage(keyword);
        return Result.success(items);
    }

    @PostMapping("/voice-search")
    public Result<List<GarbageItem>> voiceSearch(@RequestBody VoiceSearchRequest request) {
        List<GarbageItem> items = garbageService.voiceSearch(request.getVoiceText());
        return Result.success(items);
    }

    public static class VoiceSearchRequest {
        private String voiceText;

        public String getVoiceText() {
            return voiceText;
        }

        public void setVoiceText(String voiceText) {
            this.voiceText = voiceText;
        }
    }
}
