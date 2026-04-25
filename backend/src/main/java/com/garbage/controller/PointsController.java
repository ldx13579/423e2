package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.PointsRecord;
import com.garbage.entity.User;
import com.garbage.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsService pointsService;

    @GetMapping("/balance/{userId}")
    public Result<Integer> getUserPoints(@PathVariable Long userId) {
        Integer points = pointsService.getUserPoints(userId);
        return Result.success(points);
    }

    @GetMapping("/user/{userId}")
    public Result<User> getUserInfo(@PathVariable Long userId) {
        User user = pointsService.getUserById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping("/history/{userId}")
    public Result<List<PointsRecord>> getPointsHistory(@PathVariable Long userId) {
        List<PointsRecord> records = pointsService.getUserPointsHistory(userId);
        return Result.success(records);
    }

    @GetMapping("/history/{userId}/type/{type}")
    public Result<List<PointsRecord>> getPointsHistoryByType(
            @PathVariable Long userId,
            @PathVariable PointsRecord.Type type) {
        List<PointsRecord> records = pointsService.getUserPointsHistoryByType(userId, type);
        return Result.success(records);
    }

    @PostMapping("/earn")
    public Result<PointsRecord> earnPoints(@RequestBody EarnPointsRequest request) {
        try {
            PointsRecord record = pointsService.earnPoints(
                    request.getUserId(),
                    request.getPoints(),
                    request.getDescription(),
                    request.getDisposalPointId()
            );
            return Result.success("积分获取成功", record);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    public static class EarnPointsRequest {
        private Long userId;
        private Integer points;
        private String description;
        private Long disposalPointId;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Integer getPoints() {
            return points;
        }

        public void setPoints(Integer points) {
            this.points = points;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Long getDisposalPointId() {
            return disposalPointId;
        }

        public void setDisposalPointId(Long disposalPointId) {
            this.disposalPointId = disposalPointId;
        }
    }
}
