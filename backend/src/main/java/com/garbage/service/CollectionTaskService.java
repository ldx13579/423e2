package com.garbage.service;

import com.garbage.entity.CollectionTask;
import com.garbage.entity.DisposalPoint;
import com.garbage.entity.User;

import java.util.List;

public interface CollectionTaskService {
    List<CollectionTask> getAllTasks();
    CollectionTask getTaskById(Long id);
    List<CollectionTask> getTasksByStatus(CollectionTask.Status status);
    List<CollectionTask> getTasksByDriver(User driver);
    List<CollectionTask> getTasksByDisposalPoint(Long disposalPointId);
    CollectionTask createTask(DisposalPoint disposalPoint, Integer priority);
    CollectionTask assignTask(Long taskId, Long vehicleId, Long driverId);
    CollectionTask startTask(Long taskId);
    CollectionTask completeTask(Long taskId);
    CollectionTask updateTaskStatus(Long taskId, CollectionTask.Status status);
    CollectionTask cancelTask(Long taskId, String reason);
    List<CollectionTask> generateTasksFromOverflowPoints();
    List<CollectionTask> optimizeRoute(Long taskId);
}
