package com.garbage.repository;

import com.garbage.entity.CollectionTask;
import com.garbage.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionTaskRepository extends JpaRepository<CollectionTask, Long> {
    List<CollectionTask> findByStatusOrderByPriorityDescCreatedAtDesc(CollectionTask.Status status);
    List<CollectionTask> findByDriverOrderByScheduledTimeDesc(User driver);
    List<CollectionTask> findByDisposalPointIdOrderByCreatedAtDesc(Long disposalPointId);
}
