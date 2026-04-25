package com.garbage.service.impl;

import com.garbage.entity.CollectionTask;
import com.garbage.entity.DisposalPoint;
import com.garbage.entity.User;
import com.garbage.entity.Vehicle;
import com.garbage.repository.CollectionTaskRepository;
import com.garbage.repository.DisposalPointRepository;
import com.garbage.repository.UserRepository;
import com.garbage.repository.VehicleRepository;
import com.garbage.service.CollectionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CollectionTaskServiceImpl implements CollectionTaskService {

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    @Autowired
    private DisposalPointRepository disposalPointRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<CollectionTask> getAllTasks() {
        return collectionTaskRepository.findAll();
    }

    @Override
    public CollectionTask getTaskById(Long id) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(id);
        return taskOpt.orElse(null);
    }

    @Override
    public List<CollectionTask> getTasksByStatus(CollectionTask.Status status) {
        return collectionTaskRepository.findByStatusOrderByPriorityDescCreatedAtDesc(status);
    }

    @Override
    public List<CollectionTask> getTasksByDriver(User driver) {
        return collectionTaskRepository.findByDriverOrderByScheduledTimeDesc(driver);
    }

    @Override
    public List<CollectionTask> getTasksByDisposalPoint(Long disposalPointId) {
        return collectionTaskRepository.findByDisposalPointIdOrderByCreatedAtDesc(disposalPointId);
    }

    @Override
    @Transactional
    public CollectionTask createTask(DisposalPoint disposalPoint, Integer priority) {
        CollectionTask task = new CollectionTask();
        task.setDisposalPoint(disposalPoint);
        task.setStatus(CollectionTask.Status.PENDING);
        task.setPriority(priority != null ? priority : 1);
        task.setScheduledTime(LocalDateTime.now().plusHours(1));
        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public CollectionTask assignTask(Long taskId, Long vehicleId, Long driverId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(vehicleId);
        Optional<User> driverOpt = userRepository.findById(driverId);

        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在");
        }

        CollectionTask task = taskOpt.get();
        
        if (vehicleOpt.isPresent()) {
            Vehicle vehicle = vehicleOpt.get();
            task.setVehicle(vehicle);
            vehicle.setStatus(Vehicle.Status.ON_ROUTE);
            vehicleRepository.save(vehicle);
        }

        if (driverOpt.isPresent()) {
            task.setDriver(driverOpt.get());
        }

        task.setStatus(CollectionTask.Status.ASSIGNED);
        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public CollectionTask startTask(Long taskId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在");
        }

        CollectionTask task = taskOpt.get();
        if (task.getStatus() != CollectionTask.Status.ASSIGNED) {
            throw new IllegalArgumentException("只能开始已分配的任务");
        }

        task.setStatus(CollectionTask.Status.IN_PROGRESS);
        task.setStartTime(LocalDateTime.now());
        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public CollectionTask completeTask(Long taskId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在");
        }

        CollectionTask task = taskOpt.get();
        if (task.getStatus() != CollectionTask.Status.IN_PROGRESS) {
            throw new IllegalArgumentException("只能完成进行中的任务");
        }

        task.setStatus(CollectionTask.Status.COMPLETED);
        task.setCompleteTime(LocalDateTime.now());

        if (task.getVehicle() != null) {
            Vehicle vehicle = task.getVehicle();
            vehicle.setStatus(Vehicle.Status.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        DisposalPoint disposalPoint = task.getDisposalPoint();
        if (disposalPoint != null) {
            disposalPoint.setFillStatus(DisposalPoint.FillStatus.LOW);
            disposalPoint.setLastUpdateTime(LocalDateTime.now());
            disposalPointRepository.save(disposalPoint);
        }

        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public CollectionTask updateTaskStatus(Long taskId, CollectionTask.Status status) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在");
        }

        CollectionTask task = taskOpt.get();
        task.setStatus(status);
        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public CollectionTask cancelTask(Long taskId, String reason) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (!taskOpt.isPresent()) {
            throw new IllegalArgumentException("任务不存在");
        }

        CollectionTask task = taskOpt.get();
        if (task.getStatus() == CollectionTask.Status.COMPLETED) {
            throw new IllegalArgumentException("已完成的任务不能取消");
        }

        task.setStatus(CollectionTask.Status.CANCELLED);
        if (reason != null) {
            task.setRemark(reason);
        }

        if (task.getVehicle() != null) {
            Vehicle vehicle = task.getVehicle();
            vehicle.setStatus(Vehicle.Status.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        return collectionTaskRepository.save(task);
    }

    @Override
    @Transactional
    public List<CollectionTask> generateTasksFromOverflowPoints() {
        List<DisposalPoint> overflowPoints = disposalPointRepository.findOverFlowPoints();
        List<CollectionTask> tasks = new ArrayList<>();

        for (DisposalPoint point : overflowPoints) {
            List<CollectionTask> existingTasks = getTasksByDisposalPoint(point.getId());
            boolean hasPendingTask = existingTasks.stream()
                    .anyMatch(t -> t.getStatus() == CollectionTask.Status.PENDING ||
                                   t.getStatus() == CollectionTask.Status.ASSIGNED ||
                                   t.getStatus() == CollectionTask.Status.IN_PROGRESS);

            if (!hasPendingTask) {
                int priority = point.getFillStatus() == DisposalPoint.FillStatus.FULL ? 3 : 2;
                CollectionTask task = createTask(point, priority);
                tasks.add(task);
            }
        }

        return tasks;
    }

    @Override
    public List<CollectionTask> optimizeRoute(Long taskId) {
        return null;
    }
}
