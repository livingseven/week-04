package com.example.taskapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskApi() {
        return new OpenAPI().info(new Info()
                .title("Task API Week-04")
                .version("0.4.0")
                .description("综合项目：Project/Task/Comment 三模块 CRUD、关联查询、状态修改、事务"));
    }
}
