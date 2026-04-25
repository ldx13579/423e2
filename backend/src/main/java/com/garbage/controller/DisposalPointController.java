package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.DisposalPoint;
import com.garbage.service.DisposalPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disposal-points")
public class DisposalPointController {

    @Autowired
    private DisposalPointService disposalPointService;

    @GetMapping
    public Result<List<DisposalPoint>> getAllPoints() {
        List<DisposalPoint> points = disposalPointService.getAllPoints();
        return Result.success(points);
    }

    @GetMapping("/{id}")
    public Result<DisposalPoint> getPointById(@PathVariable Long id) {
        DisposalPoint point = disposalPointService.getPointById(id);
        if (point == null) {
            return Result.error(404, "投放点不存在");
        }
        return Result.success(point);
    }

    @GetMapping("/nearby")
    public Result<List<DisposalPoint>> getNearbyPoints(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false) Double radius) {
        List<DisposalPoint> points = disposalPointService.getNearbyPoints(latitude, longitude, radius);
        return Result.success(points);
    }

    @PutMapping("/{id}/fill-status")
    public Result<DisposalPoint> updateFillStatus(
            @PathVariable Long id,
            @RequestParam DisposalPoint.FillStatus status) {
        DisposalPoint point = disposalPointService.updateFillStatus(id, status);
        if (point == null) {
            return Result.error(404, "投放点不存在");
        }
        return Result.success("状态更新成功", point);
    }

    @PostMapping
    public Result<DisposalPoint> createPoint(@RequestBody DisposalPoint point) {
        DisposalPoint created = disposalPointService.createPoint(point);
        return Result.success("创建成功", created);
    }

    @PutMapping("/{id}")
    public Result<DisposalPoint> updatePoint(@PathVariable Long id, @RequestBody DisposalPoint point) {
        DisposalPoint updated = disposalPointService.updatePoint(id, point);
        if (updated == null) {
            return Result.error(404, "投放点不存在");
        }
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePoint(@PathVariable Long id) {
        disposalPointService.deletePoint(id);
        return Result.success();
    }
}
