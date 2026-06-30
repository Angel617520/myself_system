package com.example.myself_system.service.Impl;
import com.example.myself_system.dto.LoginRequest;
import com.example.myself_system.dto.RegisterRequest;
import com.example.myself_system.entity.User;
import com.example.myself_system.mapper.UserMapper;
import com.example.myself_system.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
@Service
public class UserServiceImpl implements UserService{
    public final UserMapper userMapper;
    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    @Override
    public User register(RegisterRequest request)
    {
        if(request.getUsername()==null||request.getUsername().trim().isEmpty())
        {
            throw new RuntimeException("用户名不能为空");
        }
        if (request.getPassword()==null||request.getPassword().trim().isEmpty())
        {
            throw new RuntimeException("密码不能为空!");
        }
        if (request.getNickname()==null||request.getNickname().trim().isEmpty())
        {
            throw new RuntimeException("昵称不能为空!");
        }
        User existUser=userMapper.findByUsername(request.getUsername());
        if(existUser!=null)
        {
            throw new RuntimeException("用户已存在!");
        }
        User user=new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setNickname(request.getNickname());
        LocalDateTime now=LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userMapper.insert(user);
        return user;
    }


    @Override
    public User login(LoginRequest request)
    {
        if(request.getUsername()==null||request.getUsername().trim().isEmpty())
        {
            throw new RuntimeException("用户名不能为空！");
        }
        if(request.getPassword()==null||request.getPassword().trim().isEmpty())
        {
            throw new RuntimeException("密码不能为空！");
        }
        User user=userMapper.findByUsername(request.getUsername());
        if(user==null)
        {
            throw new RuntimeException("用户不存在！");
        }
        if(!user.getPassword().equals(request.getPassword()))
        {
            throw new RuntimeException("密码错误！");
        }
        return user;
    }

    @Override
    public User getById(long id) {
        User user=userMapper.findById(id);
        if(user==null)
        {
            throw new RuntimeException("用户不存在！");
        }
        return user;
    }

}
