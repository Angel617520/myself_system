package com.example.myself_system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor

public class PageResult<T> {
    private Long total;
    private List<T> list;
}
