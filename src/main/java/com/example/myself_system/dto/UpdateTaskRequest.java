package com.example.myself_system.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateTaskRequest  {
    private String title;
    private String describtion;
    private int state;
    private int priority;
    private String deadline;
}
