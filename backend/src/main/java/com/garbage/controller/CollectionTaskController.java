package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.CollectionTask;
import com.garbage.entity.DisposalPoint;
import com.garbage.service.CollectionTaskService;
import com.garbage.service.DisposalPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collection-tasks")
public class CollectionTaskController {

    @Autowired
    private CollectionTaskService collectionTaskService;

    @Autowired
    private DisposalPointService disposalPointService;

    @GetMapping
    public Result<List<CollectionTask>> getAllTasks() {
        List<CollectionTask> tasks = collectionTaskService.getAllTasks();
        return Result.success(tasks);
    }

    @GetMapping("/{id}")
    public Result<CollectionTask> getTaskById(@PathVariable Long id) {
        CollectionTask task = collectionTaskService.getTaskById(id);
        if (task == null) {
            return Result.error(404, "任务不存在");
        }
        return Result.success(task);
    }

    @GetMapping("/status/{status}")
    public Result<List<CollectionTask>> getTasksByStatus(@PathVariable CollectionTask.Status status) {
        List<CollectionTask> tasks = collectionTaskService.getTasksByStatus(status);
        return Result.success(tasks);
    }

    @GetMapping("/disposal-point/{disposalPointId}")
    public Result<List<CollectionTask>> getTasksByDisposalPoint(@PathVariable Long disposalPointId) {
        List<CollectionTask> tasks = collectionTaskService.getTasksByDisposalPoint(disposalPointId);
        return Result.success(tasks);
    }

    @PostMapping
    public Result<CollectionTask> createTask(@RequestBody CreateTaskRequest request) {
        DisposalPoint disposalPoint = disposalPointService.getPointById(request.getDisposalPointId());
        if (disposalPoint == null) {
            return Result.error(404, "投放点不存在");
        }
        
        CollectionTask task = collectionTaskService.createTask(disposalPoint, request.getPriority());
        return Result.success("任务创建成功", task);
    }

    @PostMapping("/generate-from-overflow")
    public Result<List<CollectionTask>> generateTasksFromOverflowPoints() {
        List<CollectionTask> tasks = collectionTaskService.generateTasksFromOverflowPoints();
        return Result.success("已生成 " + tasks.size() + " 个清运任务", tasks);
    }

    @PutMapping("/{id}/assign")
    public Result<CollectionTask> assignTask(
            @PathVariable Long id,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long driverId) {
        try {
            CollectionTask task = collectionTaskService.assignTask(id, vehicleId, driverId);
            return Result.success("派单成功", task);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/start")
    public Result<CollectionTask> startTask(@PathVariable Long id) {
        try {
            CollectionTask task = collectionTaskService.startTask(id);
            return Result.success("任务开始", task);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result<CollectionTask> completeTask(@PathVariable Long id) {
        try {
            CollectionTask task = collectionTaskService.completeTask(id);
            return Result.success("任务完成", task);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<CollectionTask> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam CollectionTask.Status status) {
        try {
            CollectionTask task = collectionTaskService.updateTaskStatus(id, status);
            return Result.success("状态更新成功", task);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<CollectionTask> cancelTask(
            @PathVariable Long id,
            @RequestBody(required = false) CancelTaskRequest request) {
        try {
            String reason = request != null ? request.getReason() : null;
            CollectionTask task = collectionTaskService.cancelTask(id, reason);
            return Result.success("任务取消", task);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    public static class CreateTaskRequest {
        private Long disposalPointId;
        private Integer priority = 1;

        public Long getDisposalPointId() {
            return disposalPointId;
        }

        public void setDisposalPointId(Long disposalPointId) {
            this.disposalPointId = disposalPointId;
        }

        public Integer getPriority() {
            return priority;
        }

        public void setPriority(Integer priority) {
            this.priority = priority;
        }
    }

    public static class CancelTaskRequest {
        private String reason;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
