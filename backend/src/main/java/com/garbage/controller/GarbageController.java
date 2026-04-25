package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.entity.GarbageInfo;
import com.garbage.entity.GarbageType;
import com.garbage.service.GarbageInfoService;
import com.garbage.service.GarbageTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/garbage")
public class GarbageController {

    @Autowired
    private GarbageTypeService garbageTypeService;

    @Autowired
    private GarbageInfoService garbageInfoService;

    @GetMapping("/types")
    public Result<List<GarbageType>> getAllTypes() {
        List<GarbageType> types = garbageTypeService.getAllTypes();
        return Result.success(types);
    }

    @GetMapping("/list")
    public Result<Page<GarbageInfo>> getGarbageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) String keyword) {
        Page<GarbageInfo> page = garbageInfoService.getGarbagePage(pageNum, pageSize, typeId, keyword);
        return Result.success(page);
    }

    @GetMapping("/search")
    public Result<List<GarbageInfo>> searchGarbage(@RequestParam(required = false) String keyword) {
        List<GarbageInfo> list = garbageInfoService.searchGarbage(keyword);
        return Result.success(list);
    }

    @GetMapping("/voice-search")
    public Result<List<GarbageInfo>> voiceSearch(@RequestParam String voiceText) {
        List<GarbageInfo> list = garbageInfoService.searchGarbage(voiceText);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<GarbageInfo> getGarbageDetail(@PathVariable Long id) {
        GarbageInfo garbageInfo = garbageInfoService.getGarbageDetail(id);
        if (garbageInfo != null) {
            garbageInfoService.incrementSearchCount(id);
        }
        return Result.success(garbageInfo);
    }
}
