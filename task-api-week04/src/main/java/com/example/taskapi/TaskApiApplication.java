package com.example.taskapi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @MapperScan：扫描 mapper 包，自动生成 Mapper 实现类（不用每个接口写 @Mapper）
@MapperScan("com.example.taskapi.mapper")
@SpringBootApplication
public class TaskApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskApiApplication.class, args);
    }
}
