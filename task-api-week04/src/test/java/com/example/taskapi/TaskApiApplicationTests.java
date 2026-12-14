package com.example.taskapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// 冒烟测试：验证 Spring 容器 + MyBatis-Plus + 三张表初始化能正常启动
@SpringBootTest
@ActiveProfiles("test")
class TaskApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
