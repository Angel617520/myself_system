package com.example.myself_system.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Result<T> {
    Integer code;
    String message;
    T data;
    public static <T> Result<T> success(T data)
    {
        return new Result<>(200,"success",data);
    }
    public static Result<Void> success()
    {
        return new Result<>(200,"success",null);
    }
    public static Result<Void> error(String message)
    {
        return new Result<>(400,message,null);
    }
}
