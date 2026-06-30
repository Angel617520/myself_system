package com.example.myself_system.service;

import com.example.myself_system.dto.CreateTaskRequest;
import com.example.myself_system.dto.PageResult;
import com.example.myself_system.dto.QueryTaskRequest;
import com.example.myself_system.dto.UpdateTaskRequest;
import com.example.myself_system.entity.TaskItem;

public interface TaskService {
    TaskItem createTask(CreateTaskRequest request,long userId);
    TaskItem updateTask(Long id, UpdateTaskRequest request,long userId);
    TaskItem getTaskById(Long id,long userId);
    void deleteTaskById(Long id,long userId);
    PageResult<TaskItem> page(QueryTaskRequest request,long userId);
    void markDone(Long id,long userId);

}
