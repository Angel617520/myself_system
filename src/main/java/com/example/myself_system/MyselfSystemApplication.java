package com.example.myself_system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.myself_system.mapper")
public class MyselfSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyselfSystemApplication.class, args);
    }

}
