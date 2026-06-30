package com.example.myself_system.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class TaskItem {
    private long id;
    private long userId;
    private String title;
    private String describtion;
    private int state;
    private int priority;
    private LocalDateTime deadline;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
