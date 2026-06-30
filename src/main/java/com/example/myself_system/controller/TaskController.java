package com.example.myself_system.controller;
import com.example.myself_system.common.Result;
import com.example.myself_system.dto.CreateTaskRequest;
import com.example.myself_system.dto.PageResult;
import com.example.myself_system.dto.QueryTaskRequest;
import com.example.myself_system.dto.UpdateTaskRequest;
import com.example.myself_system.entity.TaskItem;
import com.example.myself_system.service.Impl.TaskServiceImpl;
import com.example.myself_system.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public Result<TaskItem> createTask(@RequestBody CreateTaskRequest request,HttpSession session) {
        long userId = getCurrentUserId(session);
        return Result.success(taskService.createTask(request,userId));
    }
    @GetMapping("/{id}")
    public Result<TaskItem> getTaskById(@PathVariable Long id,HttpSession session) {
        long userId = getCurrentUserId(session);
        return Result.success(taskService.getTaskById(id,userId));
    }
    @PutMapping("/{id}")
    public Result<TaskItem> updateTask(@PathVariable Long id, @RequestBody UpdateTaskRequest request,HttpSession session)
    {
        long userId = getCurrentUserId(session);
        return Result.success(taskService.updateTask(id,request,userId));
    }
    @DeleteMapping("/{id}")
    public Result<Void> deleteTaskById(@PathVariable Long id,HttpSession session)
    {
        long userId = getCurrentUserId(session);
        taskService.deleteTaskById(id,userId);
        return Result.success();
    }
    @GetMapping
    public Result<PageResult<TaskItem>> page(QueryTaskRequest request,HttpSession session) {
       long  userId = getCurrentUserId(session);
        return Result.success(taskService.page(request,userId));
    }
    @PutMapping("/{id}/done")
    public Result<Void> markDone(@PathVariable Long id,HttpSession session) {
        long userId = getCurrentUserId(session);
        taskService.markDone(id,userId);
        return Result.success();
    }
    private Long getCurrentUserId(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("当前未登录");
        }
        return userId;
    }
}
