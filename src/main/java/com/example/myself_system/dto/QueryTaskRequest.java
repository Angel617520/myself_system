package com.example.myself_system.dto;

import lombok.Data;

@Data
public class QueryTaskRequest  {
    private String keyword;
    private Integer state;
    private Integer pageNum = 1;
    private Integer pageSize = 5;
    private Integer priority;
}
