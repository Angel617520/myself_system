package com.example.myself_system.entity;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class User
{
    private long id;
    private String username;
    private String password;
    private String nickname;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
