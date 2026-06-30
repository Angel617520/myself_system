package com.example.myself_system.service.Impl;

import com.example.myself_system.dto.CreateTaskRequest;
import com.example.myself_system.dto.PageResult;
import com.example.myself_system.dto.QueryTaskRequest;
import com.example.myself_system.dto.UpdateTaskRequest;
import com.example.myself_system.entity.TaskItem;
import com.example.myself_system.mapper.TaskMapper;
import com.example.myself_system.service.TaskService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {
    private static final String TASK_DETAIL_KEY_PREFIX = "task:detail:";

    private final TaskMapper taskMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public TaskServiceImpl(TaskMapper taskMapper, StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.taskMapper = taskMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public TaskItem createTask(CreateTaskRequest request, long userId) {
        TaskItem taskItem = new TaskItem();
        taskItem.setUserId(userId);
        taskItem.setTitle(request.getTitle());
        taskItem.setDescribtion(request.getDescribtion());
        taskItem.setPriority(request.getPriority());
        taskItem.setState(request.getState());
        taskItem.setDeadline(LocalDateTime.parse(request.getDeadline()));

        LocalDateTime now = LocalDateTime.now();
        taskItem.setCreateTime(now);
        taskItem.setUpdateTime(now);

        if (taskItem.getTitle() == null || taskItem.getTitle().trim().isEmpty()) {
            throw new RuntimeException("任务标题不能为空");
        }

        taskMapper.insert(taskItem);
        return taskItem;
    }

    @Override
    public TaskItem updateTask(Long id, UpdateTaskRequest request, long userId) {
        TaskItem taskItem = taskMapper.findById(id, userId);
        if (taskItem == null) {
            throw new RuntimeException("任务不存在");
        }

        taskItem.setTitle(request.getTitle());
        taskItem.setDescribtion(request.getDescribtion());
        taskItem.setPriority(request.getPriority());
        taskItem.setState(request.getState());
        taskItem.setDeadline(LocalDateTime.parse(request.getDeadline()));
        taskItem.setUpdateTime(LocalDateTime.now());

        if (taskItem.getTitle() == null || taskItem.getTitle().trim().isEmpty()) {
            throw new RuntimeException("任务标题不能为空");
        }

        taskMapper.update(taskItem);
        deleteTaskDetailCache(id, userId);
        return taskItem;
    }

    @Override
    public TaskItem getTaskById(Long id, long userId) {
        String cacheKey = TASK_DETAIL_KEY_PREFIX + userId + ":" + id;

        try {
            String cacheValue = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cacheValue != null && !cacheValue.isEmpty()) {
                try {
                    System.out.println("from Redis query task detail: " + id);
                    return objectMapper.readValue(cacheValue, TaskItem.class);
                } catch (JsonProcessingException e) {
                    stringRedisTemplate.delete(cacheKey);
                }
            }
        } catch (RedisConnectionFailureException e) {
            System.out.println("Redis unavailable, fallback to MySQL for task detail: " + id);
        }

        System.out.println("from MySQL query task detail: " + id);
        TaskItem taskItem = taskMapper.findById(id, userId);
        if (taskItem == null) {
            throw new RuntimeException("任务不存在");
        }

        try {
            String json = objectMapper.writeValueAsString(taskItem);
            stringRedisTemplate.opsForValue().set(cacheKey, json, Duration.ofMinutes(10));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("缓存任务详情失败");
        } catch (RedisConnectionFailureException e) {
            System.out.println("Redis unavailable, skip cache write for task detail: " + id);
        }

        return taskItem;
    }

    @Override
    public void deleteTaskById(Long id, long userId) {
        TaskItem taskItem = taskMapper.findById(id, userId);
        if (taskItem == null) {
            throw new RuntimeException("任务不存在");
        }

        taskMapper.deleteById(id, userId);
        deleteTaskDetailCache(id, userId);
    }

    @Override
    public PageResult<TaskItem> page(QueryTaskRequest request, long userId) {
        Integer pageNum = request.getPageNum();
        Integer pageSize = request.getPageSize();

        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 5;
        }

        Long total = taskMapper.count(request.getKeyword(), request.getState(), request.getPriority(), userId);
        Integer offset = (pageNum - 1) * pageSize;
        List<TaskItem> list = taskMapper.page(
                request.getKeyword(),
                request.getState(),
                offset,
                pageSize,
                request.getPriority(),
                userId
        );

        return new PageResult<>(total, list);
    }

    @Override
    public void markDone(Long id, long userId) {
        TaskItem taskItem = taskMapper.findById(id, userId);
        if (taskItem == null) {
            throw new RuntimeException("任务不存在");
        }

        taskItem.setState(1);
        taskItem.setUpdateTime(LocalDateTime.now());
        taskMapper.update(taskItem);
        deleteTaskDetailCache(id, userId);
    }

    private void deleteTaskDetailCache(Long id, long userId) {
        try {
            stringRedisTemplate.delete(TASK_DETAIL_KEY_PREFIX + userId + ":" + id);
        } catch (RedisConnectionFailureException e) {
            System.out.println("Redis unavailable, skip cache delete for task detail: " + id);
        }
    }
}
