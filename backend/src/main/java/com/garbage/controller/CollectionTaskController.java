package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.dto.AssignTaskDTO;
import com.garbage.dto.CreateCollectionTaskDTO;
import com.garbage.entity.CollectionTask;
import com.garbage.service.CollectionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/collection-task")
public class CollectionTaskController {

    @Autowired
    private CollectionTaskService collectionTaskService;

    @PostMapping("/create")
    public Result<CollectionTask> createTask(@RequestBody @Valid CreateCollectionTaskDTO dto) {
        try {
            CollectionTask task = collectionTaskService.createTask(dto);
            return Result.success("任务创建成功", task);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/assign")
    public Result<CollectionTask> assignTask(@RequestBody @Valid AssignTaskDTO dto) {
        try {
            CollectionTask task = collectionTaskService.assignTask(dto);
            return Result.success("任务分配成功", task);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result<Page<CollectionTask>> getTaskPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<CollectionTask> page = collectionTaskService.getTaskPage(pageNum, pageSize, status, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<CollectionTask> getTaskDetail(@PathVariable Long id) {
        CollectionTask task = collectionTaskService.getTaskDetail(id);
        return Result.success(task);
    }

    @PostMapping("/start/{id}")
    public Result<Boolean> startTask(@PathVariable Long id) {
        try {
            boolean success = collectionTaskService.startTask(id);
            return success ? Result.success("任务开始成功", true) : Result.error("任务开始失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/complete/{id}")
    public Result<Boolean> completeTask(
            @PathVariable Long id,
            @RequestParam(required = false) String remark) {
        try {
            boolean success = collectionTaskService.completeTask(id, remark);
            return success ? Result.success("任务完成成功", true) : Result.error("任务完成失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancelTask(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        try {
            boolean success = collectionTaskService.cancelTask(id, reason);
            return success ? Result.success("任务取消成功", true) : Result.error("任务取消失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/auto-generate")
    public Result<Boolean> autoGenerateTasks() {
        try {
            collectionTaskService.autoGenerateTasks();
            return Result.success("自动生成任务成功", true);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
