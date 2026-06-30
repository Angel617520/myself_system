package com.example.myself_system.controller;

import com.example.myself_system.common.Result;
import com.example.myself_system.dto.LoginRequest;
import com.example.myself_system.dto.RegisterRequest;
import com.example.myself_system.entity.User;
import com.example.myself_system.service.UserService;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@RequestMapping("/users")
@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
public class UserController {
    public final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public Result<User> register(@RequestBody RegisterRequest request)
    {
        return Result.success(userService.register(request));
    }
@PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest request,  HttpSession session)
    {
        User user=userService.login(request);
        session.setAttribute("userId",user.getId());
        return Result.success(user);
    }
@PostMapping("/logout")
    public  Result<String> logout(HttpSession session)
    {
        session.removeAttribute("userId");
        return Result.success("注销成功");
    }
    @GetMapping("/me")
    public Result<User> me(HttpSession session)
    {
        Long userId=(Long) session.getAttribute("userId");
        if(userId==null)
        {
            throw new RuntimeException("当前未登录!");
        }
        return Result.success(userService.getById(userId));
    }
}
