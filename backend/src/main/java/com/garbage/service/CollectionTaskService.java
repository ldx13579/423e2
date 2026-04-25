package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.dto.AssignTaskDTO;
import com.garbage.dto.CreateCollectionTaskDTO;
import com.garbage.entity.CollectionTask;

public interface CollectionTaskService extends IService<CollectionTask> {
    
    CollectionTask createTask(CreateCollectionTaskDTO dto);
    
    CollectionTask assignTask(AssignTaskDTO dto);
    
    Page<CollectionTask> getTaskPage(Integer pageNum, Integer pageSize, Integer status, String keyword);
    
    CollectionTask getTaskDetail(Long id);
    
    boolean startTask(Long id);
    
    boolean completeTask(Long id, String remark);
    
    boolean cancelTask(Long id, String reason);
    
    void autoGenerateTasks();
}
