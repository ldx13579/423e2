package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.dto.ScanPointsDTO;
import com.garbage.entity.PointsRecord;
import com.garbage.service.PointsRecordService;
import com.garbage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private UserService userService;

    @Autowired
    private PointsRecordService pointsRecordService;

    @GetMapping("/balance/{userId}")
    public Result<BigDecimal> getUserPoints(@PathVariable Long userId) {
        BigDecimal points = userService.getUserPoints(userId);
        return Result.success(points);
    }

    @PostMapping("/scan")
    public Result<Boolean> scanPoints(@RequestBody @Valid ScanPointsDTO dto) {
        boolean success = pointsRecordService.addPoints(dto);
        return success ? Result.success("积分获取成功", true) : Result.error("积分获取失败");
    }

    @GetMapping("/records/{userId}")
    public Result<Page<PointsRecord>> getUserPointsRecord(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<PointsRecord> page = pointsRecordService.getUserPointsRecord(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/recent/{userId}")
    public Result<List<PointsRecord>> getRecentPointsRecord(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "5") Integer limit) {
        List<PointsRecord> list = pointsRecordService.getRecentPointsRecord(userId, limit);
        return Result.success(list);
    }
}
