package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.vo.DropPointVO;
import com.garbage.service.DropPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drop-point")
public class DropPointController {

    @Autowired
    private DropPointService dropPointService;

    @GetMapping("/list")
    public Result<List<DropPointVO>> getAllDropPoints() {
        List<DropPointVO> list = dropPointService.getAllDropPoints();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<DropPointVO>> getDropPointPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<DropPointVO> page = dropPointService.getDropPointPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<DropPointVO> getDropPointDetail(@PathVariable Long id) {
        DropPointVO dropPointVO = dropPointService.getDropPointDetail(id);
        return Result.success(dropPointVO);
    }

    @GetMapping("/status/{id}")
    public Result<DropPointVO> getDropPointStatus(@PathVariable Long id) {
        DropPointVO dropPointVO = dropPointService.getDropPointWithStatus(id);
        return Result.success(dropPointVO);
    }
}
